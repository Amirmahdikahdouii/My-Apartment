import { Img, staticFile, interpolate, Easing } from "remotion";
import {
  BatteryFull,
  Wifi,
  Moon,
  Pencil,
  Trash2,
  Users,
  Building2,
  Calculator,
  ReceiptText,
  Droplets,
  Flame,
  Zap,
  Wallet,
  Share2,
  CheckCircle2,
  ArrowRight,
  Circle,
  Sparkles,
} from "lucide-react";

const teal = "#0f6b68",
  mint = "#c8f3ee",
  gray = "#64748b";
const line: React.CSSProperties = {
  display: "flex",
  alignItems: "center",
  justifyContent: "space-between",
  gap: 7,
};
const card: React.CSSProperties = {
  background: "white",
  padding: 15,
  borderRadius: 19,
  marginBottom: 12,
  boxShadow: "0 2px 5px #1e293b10",
  border: "1px solid #e2e8f0",
};
const tab = (on = false): React.CSSProperties => ({
  borderRadius: 15,
  padding: "7px 10px",
  textAlign: "center",
  background: on ? mint : "#f1f5f9",
  color: on ? teal : gray,
  flex: 1,
  fontWeight: 700,
});
const units = [
  ["۱", "۲", "۸۵", "۴۰۰٬۰۰۰", "رضایی"],
  ["۲", "۳", "۱۱۰", "۶۰۰٬۰۰۰", "کریمی"],
  ["۳", "۱", "۷۵", "۲۰۰٬۰۰۰", "نوری"],
];
export const rise = (f: number, n = 18) =>
  interpolate(f, [0, n], [0, 1], {
    easing: Easing.out(Easing.cubic),
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });
export type Page = "home" | "units" | "bill" | "ledger" | "share";

function Units({ f }: { f: number }) {
  return (
    <>
      <div style={{ ...line, marginBottom: 14 }}>
        {["تعداد واحد", "کل متراژ", "کل نفرات"].map((s, i) => (
          <div key={s} style={{ ...tab(true), padding: 12 }}>
            {s}
            <div style={{ fontSize: 23 }}>{["۳", "۲۷۰", "۶"][i]}</div>
          </div>
        ))}
      </div>
      <div style={{ ...line, marginBottom: 14, fontSize: 13 }}>
        <b style={{ ...tab(), background: teal, color: "white" }}>
          + افزودن واحد
        </b>
        <b style={tab(true)}>ساخت سریع</b>
        <b style={tab()}>تغییر ترتیب</b>
      </div>
      {units.map(([id, count, area, , name], i) => {
        const t = rise(f - 10 - i * 16);
        return (
          <div
            key={id}
            style={{ ...card, opacity: t, translate: `${(1 - t) * 80}px 0` }}
          >
            <div style={line}>
              <Building2 color={teal} />
              <b style={{ fontSize: 18 }}>واحد {id}</b>
              <span style={{ flex: 1, color: gray }}>خانواده {name}</span>
              <Pencil size={17} color={teal} />
              <Trash2 color="#dc2626" size={18} />
            </div>
            <div style={{ ...line, margin: "10px 0" }}>
              <span style={tab()}>طبقه {id}</span>
              <span style={tab()}>{area} متر مربع</span>
              <span style={tab(true)}>
                <Users size={14} /> {count} نفر
              </span>
            </div>
            <div style={{ ...line, fontSize: 13, color: gray }}>
              بدون صورتحساب<b style={{ color: teal }}>دفتر حساب و پرداخت‌ها</b>
            </div>
          </div>
        );
      })}
    </>
  );
}
function Bill({ scroll, f }: { scroll: number; f: number }) {
  return (
    <div style={{ translate: `0 ${-scroll}px` }}>
      <div
        style={{
          position: "relative",
          height: 145,
          borderRadius: 20,
          overflow: "hidden",
          marginBottom: 13,
        }}
      >
        <Img
          src={staticFile("city.jpg")}
          style={{ width: "100%", height: "100%", objectFit: "cover" }}
        />
        <div
          style={{
            ...line,
            position: "absolute",
            inset: 0,
            background: "linear-gradient(transparent,#001d24da)",
            alignItems: "end",
            padding: 18,
            color: "white",
            fontWeight: 700,
            fontSize: 22,
          }}
        >
          ساختمان سرو
          <Pencil size={20} />
        </div>
      </div>
      <div style={{ ...line, marginBottom: 14 }}>
        {[Flame, Droplets, Zap, Wallet].map((Icon, i) => (
          <div
            key={i}
            style={{
              ...tab(),
              background: i === 1 ? "#e0f2fe" : "white",
              border: i === 1 ? "2px solid #0284c7" : "2px solid white",
              padding: 9,
            }}
          >
            <Icon
              size={27}
              color={["#d97706", "#0284c7", "#6366f1", "#9333ea"][i]}
            />
            <div>{["گاز", "آب", "برق مشاع", "شارژ"][i]}</div>
          </div>
        ))}
      </div>
      <div style={card}>
        <b>دوره فصلی سال</b>
        <div style={{ ...line, marginTop: 10 }}>
          <div style={tab()}>
            ۶ ماه اول سال
            <br />
            بهار و تابستان
          </div>
          <div style={tab(true)}>
            ۶ ماه دوم سال
            <br />
            پاییز و زمستان
          </div>
        </div>
      </div>
      <div style={card}>
        <div style={line}>
          <b>مبنای تقسیم هزینه</b>
          <span style={{ color: "#b45309" }}>
            <Sparkles size={15} /> پیشنهاد فصلی
          </span>
        </div>
        <div style={{ ...line, marginTop: 12, fontSize: 13 }}>
          <span style={tab()}>متراژ (متر²)</span>
          <span style={tab(true)}>تعداد نفرات</span>
          <span style={tab()}>تعداد واحدها</span>
        </div>
      </div>
      <div style={card}>
        <b>واحدهای مشمول این دوره (۳ از ۳)</b>
        <div style={{ ...line, marginTop: 12 }}>
          {units.map(([id]) => (
            <span key={id} style={tab(true)}>
              ✓ واحد {id}
            </span>
          ))}
        </div>
      </div>
      <div style={card}>
        مبلغ کل قبض (تومان)
        <div
          style={{
            ...line,
            border: `2px solid ${teal}`,
            borderRadius: 12,
            padding: 10,
            margin: "5px 0 10px",
            color: teal,
          }}
        >
          {" "}
          <b style={{ fontSize: 24 }}>۱٬۲۰۰٬۰۰۰</b>تومان
        </div>
        عنوان یا ماه دوره (اختیاری)
        <div style={{ ...tab(), marginTop: 5, textAlign: "right" }}>آبان</div>
      </div>
      <div style={{ ...card, ...line, background: mint, color: teal }}>
        سهم هر نفر<b style={{ fontSize: 20 }}>۲۰۰٬۰۰۰ تومان</b>
      </div>
      <div style={card}>
        <b style={{ fontSize: 18 }}>سهم پرداختی واحدهای فعال</b>
        {units.map(([id, count, , price], i) => (
          <div
            key={id}
            style={{
              ...line,
              padding: "15px 0",
              borderBottom: "1px solid #e2e8f0",
              opacity: rise(f - 61 - i * 8),
            }}
          >
            <b>واحد {id}</b>
            <span style={{ color: gray }}>{count} نفر</span>
            <b style={{ color: teal, fontSize: 17 }}>{price} تومان</b>
          </div>
        ))}
      </div>
      <div style={line}>
        <b style={{ ...tab(), background: teal, color: "white", padding: 13 }}>
          ثبت در سابقه
        </b>
        <b style={{ ...tab(true), padding: 13 }}>
          <Share2 size={15} /> ارسال گزارش
        </b>
      </div>
    </div>
  );
}
function Ledger({ paid }: { paid: boolean }) {
  return (
    <>
      <div style={{ ...card, ...line }}>
        <ArrowRight />
        <b style={{ fontSize: 19 }}>واحد ۲ · خانواده کریمی</b>
        <Share2 color={teal} />
      </div>
      <div style={line}>
        {["جمع کل ثبت‌شده", "پرداخت‌شده", "مانده بدهکاری"].map((s, i) => (
          <div
            key={s}
            style={{
              ...card,
              flex: 1,
              textAlign: "center",
              padding: "15px 3px",
              fontSize: 13,
              color: [teal, "#059669", "#b45309"][i],
            }}
          >
            {s}
            <div style={{ fontSize: 19, fontWeight: 700, marginTop: 8 }}>
              {i === (paid ? 2 : 1) ? "۰" : "۶۰۰٬۰۰۰"}
            </div>
            تومان
          </div>
        ))}
      </div>
      <div style={{ ...line, fontSize: 13 }}>
        <span style={tab(true)}>همه</span>
        <span style={tab()}>فقط بدهکاری‌ها</span>
        <span style={tab()}>پرداخت‌شده‌ها</span>
      </div>
      <p style={{ color: gray }}>
        برای ثبت پرداخت یا تغییر وضعیت، روی هر ردیف بزنید.
      </p>
      <div style={card}>
        <div style={line}>
          <Droplets color="#0284c7" />
          <b style={{ fontSize: 18 }}>قبض آب · آبان</b>
          <b>۶۰۰٬۰۰۰ تومان</b>
        </div>
        <div
          style={{
            ...line,
            marginTop: 20,
            background: paid ? "#d1fae5" : "#fef3c7",
            padding: 12,
            borderRadius: 15,
            color: paid ? "#047857" : "#b45309",
          }}
        >
          {paid ? "تسویه شده" : "پرداخت نشده"}
          {paid ? <CheckCircle2 /> : <Circle />}
        </div>
      </div>
    </>
  );
}
export function Phone({ page, f }: { page: Page; f: number }) {
  const ledger = page === "ledger",
    list = page === "units",
    share = page === "share";
  const sheet = share ? rise(f - 55) : 0;
  const tap = rise(f - 48, 20);
  return (
    <div
      style={{
        width: 400,
        height: 800,
        borderRadius: 42,
        background: "#f4f6f8",
        color: "#111827",
        overflow: "hidden",
        position: "relative",
        fontSize: 15,
        boxShadow:
          "0 0 0 10px #09171d, 0 0 0 13px #89a5aa, 0 32px 50px #00181c80",
      }}
    >
      <div
        style={{
          ...line,
          padding: "9px 28px",
          background: "white",
          direction: "ltr",
          fontSize: 13,
        }}
      >
        <b>۹:۴۱</b>
        <span>
          <Wifi size={15} /> <BatteryFull size={17} />
        </span>
      </div>
      <div
        style={{
          ...line,
          padding: "6px 21px 13px",
          fontSize: 21,
          background: "white",
        }}
      >
        <b>
          {ledger
            ? "دفتر حساب واحد"
            : list
              ? "واحدها و حساب"
              : "دستیار ساختمان"}
        </b>
        <Moon size={22} color={teal} />
      </div>
      <div style={{ height: 632, overflow: "hidden", padding: 14 }}>
        {list ? (
          <Units f={f} />
        ) : ledger ? (
          <Ledger paid={f >= 60} />
        ) : (
          <Bill
            scroll={
              share
                ? 610
                : page === "bill"
                  ? 370 * rise(f, 23) + 240 * rise(f - 50, 21)
                  : 0
            }
            f={share ? 130 : f}
          />
        )}
      </div>
      {ledger && tap > 0 && tap < 1 ? (
        <div
          style={{
            position: "absolute",
            left: 26,
            top: 448,
            width: 60,
            height: 60,
            borderRadius: 50,
            background: "#10b98155",
            border: "2px solid #059669",
            scale: tap * 1.8,
            opacity: 1 - tap,
          }}
        />
      ) : null}
      <div
        style={{
          ...line,
          background: "white",
          padding: "12px 14px",
          position: "absolute",
          bottom: 0,
          width: "100%",
          height: 82,
        }}
      >
        {[Calculator, Building2, ReceiptText].map((I, i) => (
          <div
            key={i}
            style={{
              flex: 1,
              textAlign: "center",
              fontWeight: 700,
              fontSize: 13,
              color: gray,
            }}
          >
            <span
              style={{
                ...tab(i === (list || ledger ? 1 : 0)),
                display: "block",
                width: 66,
                margin: "auto",
                padding: 3,
              }}
            >
              <I size={21} />
            </span>
            {["محاسبه و ثبت", "واحدها و حساب", "سابقه قبوض"][i]}
          </div>
        ))}
      </div>
      {sheet > 0 ? (
        <div
          style={{
            position: "absolute",
            inset: 0,
            background: `rgba(1,26,29,${sheet * 0.55})`,
          }}
        >
          <div
            style={{
              position: "absolute",
              bottom: 0,
              width: "100%",
              borderRadius: 30,
              padding: 25,
              background: "white",
              translate: `0 ${(1 - sheet) * 100}%`,
              lineHeight: 2,
              fontSize: 18,
            }}
          >
            <div style={line}>
              <b>ارسال گزارش</b>
              <Share2 color={teal} />
            </div>
            <hr />
            <b>ساختمان سرو</b>
            <br />
            قبض آب — آبان
            <br />
            روش تقسیم: بر اساس تعداد نفرات
            <br />
            مبلغ کل: ۱٬۲۰۰٬۰۰۰ تومان
            <br />
            سهم هر نفر: ۲۰۰٬۰۰۰ تومان
            <hr />
            {units.map(([id, , , price]) => (
              <div style={line} key={id}>
                واحد {id}
                <b style={{ color: teal }}>{price} تومان</b>
              </div>
            ))}
          </div>
        </div>
      ) : null}
    </div>
  );
}

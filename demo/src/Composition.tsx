import {
  AbsoluteFill,
  Html5Audio,
  Img,
  Interactive,
  Sequence,
  staticFile,
  Track,
  useCurrentFrame,
  useVideoConfig,
} from "remotion";
import { Phone, rise, type Page } from "./Phone";

const Canvas = ({ children }: { children: React.ReactNode }) => (
  <AbsoluteFill
    lang="fa"
    dir="rtl"
    style={{
      background:
        "radial-gradient(ellipse at 20% 76%, #147973, #043b40 54%, #05252f)",
      fontFamily: "Vazir",
      color: "white",
    }}
  >
    <style>{`@font-face{font-family:Vazir;src:url(${staticFile("vazirmatn_regular.ttf")})} @font-face{font-family:Vazir;font-weight:700;src:url(${staticFile("vazirmatn_bold.ttf")})}`}</style>
    <Img
      src={staticFile("city.jpg")}
      style={{
        position: "absolute",
        bottom: 0,
        width: "100%",
        height: "72%",
        objectFit: "cover",
        opacity: 0.25,
        maskImage: "linear-gradient(transparent,black)",
      }}
    />
    {[0, 1, 2, 3].map((i) => (
      <div
        key={i}
        style={{
          position: "absolute",
          width: `${52 + i * 11}%`,
          aspectRatio: "1",
          border: "2px solid #9bfff31a",
          borderRadius: "50%",
          left: `${-i * 5.5}%`,
          top: `${10 - i * 8}%`,
        }}
      />
    ))}
    {children}
  </AbsoluteFill>
);

function Scene({
  page,
  children,
  still = false,
}: {
  page?: Page;
  children: React.ReactNode;
  still?: boolean;
}) {
  const frame = useCurrentFrame(),
    { width, height, durationInFrames } = useVideoConfig();
  const f = still ? 72 : frame,
    tall = width < height,
    hero = !page,
    banner = width === 1600;
  const enter = rise(f, 17),
    exit = still || hero ? 0 : rise(f - durationInFrames + 10, 10);
  const zoom = hero ? 1 : enter * 0.08 + 0.92 - exit * 0.04;
  const scale = tall ? (page === "home" ? 1.3 : 1.54) : banner ? 0.85 : 0.76;
  return (
    <AbsoluteFill style={{ justifyContent: "center", alignItems: "center" }}>
      {page ? (
        <div
          style={{
            position: "absolute",
            top: (tall ? 1090 : banner ? 407 : 360) - 400,
            left: (tall ? 540 : banner ? 400 : 310) - 200,
            scale: scale * zoom,
            translate: `0 ${(1 - enter) * 130 + Math.sin(f * 0.05) * 7 + exit * 56}px`,
            rotate: `${(1 - enter) * -7 + (page === "home" ? -5 : 1.3 * Math.cos(f * 0.03))}deg`,
            opacity: 1 - exit,
          }}
        >
          <Phone page={page} f={f} />
        </div>
      ) : null}
      <div
        style={{
          position: "absolute",
          width: hero ? "95%" : tall ? "94%" : "55%",
          right: hero ? "2.5%" : tall ? "3%" : "5%",
          top: tall && !hero ? 120 : "50%",
          textAlign: hero || tall ? "center" : "right",
          translate: `0 ${tall && !hero ? 0 : -50}%`,
          opacity: 1 - exit,
        }}
      >
        {page === "home" || (hero && durationInFrames === 120) ? (
          <Img
            src={staticFile("icon.png")}
            style={{
              width: hero ? 190 : tall ? 124 : 110,
              borderRadius: "26%",
              boxShadow: "0 12px 35px #00161960",
              scale: 0.65 + 0.35 * enter,
            }}
          />
        ) : null}
        <div
          style={{
            fontSize: hero ? 104 : tall ? 84 : banner ? 100 : 76,
            fontWeight: 700,
            lineHeight: 1.55,
            whiteSpace: "nowrap",
            translate: `0 ${(1 - enter) * 48}px`,
            opacity: enter,
          }}
        >
          {children}
        </div>
        <div
          style={{
            width: 110 * rise(f - 12),
            height: 7,
            background: "#fbbf64",
            borderRadius: 20,
            margin: hero || tall ? "32px auto" : "32px 0",
          }}
        />
      </div>
    </AbsoluteFill>
  );
}
const Sub = ({ children }: { children: string }) => {
  const frame = useCurrentFrame();
  const { width, height } = useVideoConfig();
  const t = width === 1600 ? 1 : rise(frame - 7);
  return (
    <div
      style={{
        fontWeight: 400,
        color: "#adf9e6",
        fontSize: width < height ? 46 : width === 1600 ? 49 : 39,
        opacity: t,
        translate: `0 ${(1 - t) * 32}px`,
      }}
    >
      {children}
    </div>
  );
};
export function Film() {
  const { width } = useVideoConfig();
  return (
    <Canvas>
      {width === 1080 ? <Html5Audio src={staticFile("score.wav")} /> : null}
      <Track name="روایت">
        <Sequence name="قبض آب" durationInFrames={90}>
          <Scene>
            <Interactive.Div name="سؤال">سهم هر واحد چقدره؟</Interactive.Div>
            <Sub>یک قبض آب، سه واحد، شش نفر</Sub>
          </Scene>
        </Sequence>
        <Sequence name="معرفی" from={90} durationInFrames={90}>
          <Scene page="home">
            <Interactive.Div name="نام برنامه">دستیار ساختمان</Interactive.Div>
            <Sub>از تقسیم قبض تا ثبت پرداخت</Sub>
          </Scene>
        </Sequence>
        <Sequence name="واحدها" from={180} durationInFrames={150}>
          <Scene page="units">
            <Interactive.Div name="ثبت">اول، ثبت واحدها</Interactive.Div>
            <Sub>متراژ و تعداد نفرات رو یک بار وارد کن</Sub>
          </Scene>
        </Sequence>
        <Sequence name="محاسبه" from={330} durationInFrames={150}>
          <Scene page="bill">
            <Interactive.Div name="مبلغ">۱٬۲۰۰٬۰۰۰ تومان</Interactive.Div>
            <Sub>سهم هر نفر از قبض آب: ۲۰۰٬۰۰۰ تومان</Sub>
          </Scene>
        </Sequence>
        <Sequence name="دفتر حساب" from={480} durationInFrames={150}>
          <Scene page="ledger">
            <Interactive.Div name="تسویه">واحد ۲ پرداخت کرد؟</Interactive.Div>
            <Sub>با یک لمس، پرداخت رو ثبت کن</Sub>
          </Scene>
        </Sequence>
        <Sequence name="اشتراک" from={630} durationInFrames={150}>
          <Scene page="share">
            <Interactive.Div name="گزارش">گزارش آماده‌ست</Interactive.Div>
            <Sub>سهم هر واحد رو به گروه ساختمان بفرست</Sub>
          </Scene>
        </Sequence>
        <Sequence name="پایان" from={780} durationInFrames={120}>
          <Scene>
            <Interactive.Div name="برند">دستیار ساختمان</Interactive.Div>
            <Sub>مدیریت ساده‌تر، حساب‌وکتاب شفاف‌تر</Sub>
          </Scene>
        </Sequence>
      </Track>
    </Canvas>
  );
}
export const Banner = () => (
  <Canvas>
    <Scene page="home" still>
      دستیار ساختمان<Sub>تقسیم هزینه‌ها و پیگیری پرداخت هر واحد</Sub>
    </Scene>
  </Canvas>
);
export const Gallery = () => (
  <Canvas>
    <div
      style={{
        position: "relative",
        display: "flex",
        justifyContent: "space-evenly",
        alignItems: "center",
        height: "100%",
      }}
    >
      <Phone page="units" f={120} />
      <Phone page="bill" f={125} />
      <Phone page="ledger" f={110} />
    </div>
  </Canvas>
);

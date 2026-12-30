import { Composition, Still } from "remotion";
import { Film, Banner, Gallery } from "./Composition";

export const RemotionRoot: React.FC = () => {
  return (
    <>
      <Composition
        id="Channel"
        width={1080}
        height={1920}
        fps={30}
        durationInFrames={900}
        component={Film}
      />
      <Composition
        id="Preview"
        width={1280}
        height={720}
        fps={30}
        durationInFrames={900}
        component={Film}
      />
      <Still id="Banner" width={1600} height={700} component={Banner} />
      <Still id="Gallery" width={1500} height={940} component={Gallery} />
    </>
  );
};

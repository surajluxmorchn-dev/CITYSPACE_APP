import { useEffect, useState } from "react";
import burgerLayer1 from "../../../assets/hero.png";
import burgerLayer2 from "../../../assets/biryani-bowl.png";
import burgerLayer3 from "../../../assets/tomato_l.png";
import burgerLayer4 from "../../../assets/onion1.png";
import burgerLayer5 from "../../../assets/herb-a.png";
import burgerLayer6 from "../../../assets/banner1.jpg";
import storeImg from "../../../assets/stores banner.jpg";
import playImg from "../../../assets/play banner.jpg";
import activitiesImg from "../../../assets/activities banner.jpg";
import eventsImg from "../../../assets/events banner.jpg";
import "./LoadingTransition.css";

// Shows a themed loading animation (with a "ding") before moving to the next page.
// Usage: <LoadingTransition type="Dining" onDone={() => navigate(...)} />

const SCENES = {
  Dining: {
    title: "Cooking up your dining space…",
    messages: ["Toasting the buns…", "Melting the cheese…", "Stacking your burger…"],
    svg: () => {
      const compressOffsets = ["-16px", "-9px", "-2px", "5px", "14px", "24px"];
      return `<div class="burger-asset-wrap burger-layers-wrap">${[burgerLayer1, burgerLayer2, burgerLayer3, burgerLayer4, burgerLayer5, burgerLayer6]
        .map((src, i) => `<img src="${src}" alt="Burger layer ${i + 1}" class="burger-drop-layer" style="animation-delay:${(i * 0.24).toFixed(2)}s, 1.80s;--cy:${compressOffsets[i]}" />`)
        .join("")}<span class="asset-floor-shadow"></span></div>`;
    },
  },
  Events: {
    title: "Setting the stage for your event…",
    messages: ["Hanging the lights…", "Inviting the guests…", "Opening the doors…"],
    svg: () => `<div class="burger-asset-wrap lt-stage-events"><img src="${eventsImg}" alt="Events stage" class="burger-asset-img lt-anim-events" /><span class="asset-floor-shadow"></span></div>`,
  },
  Stores: {
    title: "Opening your store…",
    messages: ["Stocking the shelves…", "Hanging the sign…", "Flipping the sign to Open…"],
    svg: () => `<div class="burger-asset-wrap"><img src="${storeImg}" alt="Store" class="burger-asset-img lt-anim-stores" /><span class="asset-floor-shadow"></span></div>`,
  },
  Activities: {
    title: "Getting your activities ready…",
    messages: ["Tying the laces…", "Marking the route…", "Ready, set, go!"],
    svg: () => `<div class="burger-asset-wrap"><img src="${activitiesImg}" alt="Activities" class="burger-asset-img lt-anim-activities" /><span class="asset-floor-shadow"></span></div>`,
  },
  Play: {
    title: "Setting up the play zone…",
    messages: ["Powering up the arena…", "Warming up the controls…", "Time to play!"],
    svg: () => `<div class="burger-asset-wrap"><img src="${playImg}" alt="Play controller" class="burger-asset-img lt-anim-play" /><span class="asset-floor-shadow"></span></div>`,
  },
};

function playDing() {
  try {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    const ctx = new Ctx();
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = "sine";
    osc.frequency.value = 1318;
    gain.gain.setValueAtTime(0.18, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 1.1);
    osc.connect(gain).connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + 1.1);
  } catch {
    /* sound is optional */
  }
}

function LoadingTransition({ type, onDone, duration = 3300 }) {
  const scene = SCENES[type];
  const [on, setOn] = useState(false);

  useEffect(() => {
    if (!scene) {
      onDone?.();
      return undefined;
    }
    const frame = requestAnimationFrame(() => setOn(true));
    playDing();
    const timer = setTimeout(() => onDone?.(), duration);
    return () => {
      cancelAnimationFrame(frame);
      clearTimeout(timer);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [type]);

  if (!scene) return null;

  return (
    <div className={`ld${on ? " on" : ""}`} role="status" aria-live="polite">
      <div className="ld-box">
        <div className="stage" dangerouslySetInnerHTML={{ __html: scene.svg() }} />
      </div>
    </div>
  );
}

export default LoadingTransition;

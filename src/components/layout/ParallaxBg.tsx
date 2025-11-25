import { useEffect, useRef } from "react";

import layer2 from "../../assets/background/tictactoe_background_layer2.png";
import layer3 from "../../assets/background/tictactoe_background_layer3.png";
import layer4 from "../../assets/background/tictactoe_background_layer4.png";
import layer5 from "../../assets/background/tictactoe_background_layer5.png";
import layer6 from "../../assets/background/tictactoe_background_layer6.png";

const layers = [
    { src: layer2, factor: 25, scale: 0.7 },
    { src: layer3, factor: 30, scale: 0.8 },
    { src: layer4, factor: 35, scale: 0.9 },
    { src: layer5, factor: 40, scale: 1 },
    { src: layer6, factor: 45, scale: 0.7 },  // foreground fastest
];

export default function ParallaxBG() {
    const refs = useRef<HTMLImageElement[]>([]);

    useEffect(() => {
        function handleMouseMove(e: MouseEvent) {
            const { innerWidth, innerHeight } = window;

            const x = (e.clientX / innerWidth - 0.5) * 2;
            const y = (e.clientY / innerHeight - 0.5) * 2;

            refs.current.forEach((img, index) => {
                if (!img) return;

                const { factor, scale } = layers[index];

                img.style.transform =
                    `translate(${x * factor}px, ${y * factor}px) scale(${scale})`;
            });
        }

        window.addEventListener("mousemove", handleMouseMove);
        return () => window.removeEventListener("mousemove", handleMouseMove);
    }, []);

    return (
        <div
            style={{
                position: "fixed",
                inset: 0,
                overflow: "hidden",
                zIndex: -1,
            }}
        >
            {layers.map((layer, index) => (
                <img
                    key={index}
                    src={layer.src}
                    ref={(el) => {
                        if (el) refs.current[index] = el;
                    }}
                    style={{
                        position: "absolute",
                        width: "120%",
                        height: "120%",
                        top: "-10%",
                        left: "-10%",
                        objectFit: "cover",
                        pointerEvents: "none",
                        transition: "transform 0.1s ease-out",
                    }}
                />
            ))}
        </div>
    );
}

import { useEffect } from "react";
// @ts-ignore
import confetti from "canvas-confetti";

export default function MatchResultConfetti() {


    useEffect(() => {
        const defaults = {
            spread: 400,
            ticks: 50,
            gravity: 0,
            decay: 0.94,
            startVelocity: 30,
            colors: ['FFE400', 'FFBD00', 'E89400', 'FFCA6C', 'FDFFB8']
        };

        function shoot() {
            confetti({
                ...defaults,
                particleCount: 60,
                scalar: 1.2,
                shapes: ['star'],
                origin: { x: 0.5, y: 0.3 } // center & higher
            });

            confetti({
                ...defaults,
                particleCount: 20,
                scalar: 0.75,
                shapes: ['circle']
            });
        }

        // same timing as the demo
        shoot();
        // setTimeout(shoot, 100);
        // setTimeout(shoot, 200);

    }, []); // run once on mount

    return null; // no UI needed
}

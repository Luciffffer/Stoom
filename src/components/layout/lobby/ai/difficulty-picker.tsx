import { Label } from "@/components/ui/label";
import {RadioGroup, RadioGroupItem} from "@/components/ui/radio-group.tsx";
import {AlertCircle, Star, Zap} from "lucide-react";
import {type FC, type SVGProps, useId} from "react";

export type Difficulty = "easy" | "normal" | "hard";

interface Props {
    difficulty: Difficulty;
    onDifficultyChange: (value: Difficulty) => void;
}

export function DifficultyPicker({ difficulty, onDifficultyChange }: Props) {
    const id = useId();

    const options: { value: Difficulty; label: string; description: string; Icon: FC<SVGProps<SVGSVGElement>>; color: string }[] = [
        { value: "easy", label: "Easy", description: "Perfect for beginners", Icon: Star, color: "text-yellow-500" },
        { value: "normal", label: "Normal", description: "Balanced challenge", Icon: Zap, color: "text-orange-500" },
        { value: "hard", label: "Hard", description: "Expert level play", Icon: AlertCircle, color: "text-red-500" },
    ];

    return (
        <RadioGroup
            className="grid grid-cols-1 sm:grid-cols-3 gap-4 w-full px-5 pb-6"
            value={difficulty}
            onValueChange={(value) => onDifficultyChange(value as Difficulty)}
        >
            {options.map(({ value, label, description, Icon, color }) => (
                <div
                    key={value}
                    className="relative flex w-full flex-col items-center gap-3 rounded-lg border-2 border-input p-6 shadow-sm cursor-pointer transition-all hover:border-primary/30 hover:shadow-md data-[state=checked]:border-primary data-[state=checked]:bg-primary/5"
                >
                    <RadioGroupItem
                        value={value}
                        id={`${id}-${value}`}
                        className="order-1 size-5 after:absolute after:inset-0 [&_svg]:size-3"
                    />
                    <div className="grid grow justify-items-center gap-2 text-center">
                        <Icon className={`h-8 w-8 ${color}`} />
                        <Label htmlFor={`${id}-${value}`} className="text-base font-semibold cursor-pointer">
                            {label}
                        </Label>
                        <p className="text-xs text-muted-foreground">{description}</p>
                    </div>
                </div>
            ))}
        </RadioGroup>
    );
}

import {Card, CardContent, CardFooter} from "@/components/ui/card.tsx";
import {Avatar, AvatarFallback, AvatarImage} from "@radix-ui/react-avatar";


interface LobbyPlayerCardProps {
    imageUrl: string,
    name: string
}

export function LobbyPlayerCard({imageUrl, name}: LobbyPlayerCardProps) {

    return (
        <Card className="w-40 flex flex-col items-center justify-center h-55">
            <CardContent className="pt-6">
                <div className="h-24 w-24 rounded-2xl overflow-hidden">
                    <Avatar className="h-full w-full">
                        <AvatarImage
                            src={imageUrl}
                            className="w-full h-full object-cover"
                        />
                        <AvatarFallback>CN</AvatarFallback>
                    </Avatar>
                </div>
            </CardContent>
            <CardFooter>
                <p className="text-primary-foreground text-xl">{name}</p>

            </CardFooter>
        </Card>
    )
}
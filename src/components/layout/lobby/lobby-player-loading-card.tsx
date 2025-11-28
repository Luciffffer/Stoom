import {Card, CardContent} from "@/components/ui/card.tsx";
import {Avatar} from "@radix-ui/react-avatar";
import {Spinner} from "@/components/ui/spinner"


export function LoadingLobbyPlayerCard() {

    return (
        <Card className="w-40 flex flex-col items-center justify-center h-55">
            <CardContent>
                <div className=" w-24 h-24 rounded-2xl overflow-hidden">
                    <Avatar className="h-full w-full">
                        <Spinner className="size-6 text-green-500 w-full h-full object-cover"/>
                    </Avatar>
                </div>
            </CardContent>
        </Card>
    )
}
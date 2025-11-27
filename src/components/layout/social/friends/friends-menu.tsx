import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group.tsx";
import {SearchIcon, UserRound, UserRoundPlus} from "lucide-react";
import {Badge} from "@/components/ui/badge.tsx";



interface FriendsMenuProps {
    activeTab: "friends" | "requests" | "add";
    setActiveTab: (tab: "friends" | "requests" | "add") => void;
    friendRequestCount?: number;
}

export function FriendsMenu({ activeTab, setActiveTab, friendRequestCount }: FriendsMenuProps) {



    const toggleFriendRequests = () => {
        setActiveTab(activeTab === "requests" ? "friends" : "requests");
    };

    const toggleAdd = () => {
        setActiveTab(activeTab === "add" ? "friends" : "add");
    };

    return (
        <div className="flex justify-between items-center gap-3 mb-5">
            <InputGroup>
                <InputGroupInput placeholder="Search Friends" />
                <InputGroupAddon>
                    <SearchIcon />
                </InputGroupAddon>
            </InputGroup>

            {/* Friend Requests toggle with badge */}
            <div className="relative cursor-pointer" onClick={toggleFriendRequests}>
                <UserRound
                    className={`transition ${
                        activeTab === "requests"
                            ? "text-primary"
                            : "text-muted-foreground"
                    }`}
                />

                {friendRequestCount && friendRequestCount > 0 && (
                    <Badge className=" absolute -top-2 -right-2 w-4.5  h-4.5 rounded-full px-1 font-mono text-[12px] select-none  tabular-nums" variant="destructive">
                        {friendRequestCount}
                    </Badge>
                )}
            </div>

            {/* Add friend toggle */}
            <UserRoundPlus
                className={`cursor-pointer transition ${
                    activeTab === "add" ? "text-primary" : "text-muted-foreground"
                }`}
                onClick={toggleAdd}
            />
        </div>
    );
}

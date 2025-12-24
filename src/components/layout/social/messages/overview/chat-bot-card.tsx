import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { useSendAiMessage } from '@/hooks/chat/use-send-message.ts';

export function ChatBotCard() {
  const { handleSendAiBotMessage } = useSendAiMessage();
  return (
    <div
      className="group/card flex justify-between items-center w-full p-2 rounded-md hover:cursor-pointer hover:bg-muted transition-all duration-300 ease-in-out"
      onClick={handleSendAiBotMessage}
    >
      <div className="flex gap-4 items-center">
        <Avatar className="w-10 h-10">
          <AvatarImage src="/img/chatbot-avatar.png" alt="ai chatbot avatar" />
          <AvatarFallback>ai</AvatarFallback>
        </Avatar>

        <h5 className="text-muted-foreground group-hover/card:text-foreground transition-all duration-300 ease-in-out font-medium text-sm mb-0">
          Chatbot
        </h5>
      </div>
    </div>
  );
}

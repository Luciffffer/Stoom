import { Button } from '@/components/ui/button.tsx';
import { SendHorizonalIcon } from 'lucide-react';
import {
  useCallback,
  useId,
  useState,
  useRef,
  type KeyboardEvent,
} from 'react';
import { Textarea } from '@/components/ui/textarea.tsx';

interface ChatFooterProps {
  isLoading?: boolean;
  onSendMessage?: (message: string) => void;
}

export function ChatFooter({ isLoading, onSendMessage }: ChatFooterProps) {
  const id = useId();
  const [message, setMessage] = useState('');
  const textareaRef = useRef<HTMLTextAreaElement>(null);

  const sendMessage = useCallback(() => {
    // if (message.trim() !== '') {
    // console.log('Message sent:', message.trim());
    onSendMessage?.(message);
    setMessage('');
    if (textareaRef.current) {
      textareaRef.current.focus();
    }
    // }
  }, [message]);

  const handleKeyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      if (!isLoading) {
        sendMessage();
      }
    }
  };

  return (
    <div className="py-3 static mb-1">
      <div className="relative flex">
        <Textarea
          id={id}
          ref={textareaRef}
          value={message}
          onChange={e => setMessage(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="Send message (Shift + Enter for new line)"
          className="pr-12 min-h-[40px] max-h-40 resize-none overflow-y-auto w-full"
          rows={1}
        />
        <Button
          variant="ghost"
          size="icon"
          onClick={sendMessage}
          disabled={message === '' || isLoading}
          className="text-muted-foreground focus-visible:ring-ring/50 absolute top-0.5 right-0 m-2 mt-0 rounded-full hover:bg-transparent hover:text-primary transition-all duration-300 ease-in-out"
        >
          <SendHorizonalIcon />
          <span className="sr-only">Send Message</span>
        </Button>
      </div>
    </div>
  );
}

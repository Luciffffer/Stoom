import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useCreateConversation } from '@/hooks/chat/use-conversations.ts';
import type { NewConversationDto } from '@/model/chat/conversation.ts';
import { toast } from 'sonner';

interface UseSendMessageProps {
  onOpenNewConversation: (conversationId: string) => void;
}

export function useSendMessage({ onOpenNewConversation }: UseSendMessageProps) {
  const { loggedInUser } = useContext(SecurityContext);

  const { mutate: createConversation, isPending } = useCreateConversation();

  const handleSendMessage = (otherUserId: string) => {
    const currentUserId = loggedInUser?.id;
    if (!currentUserId) {
      return;
    }

    const newConversationData: NewConversationDto = {
      type: 'DIRECT',
      participantIds: [currentUserId, otherUserId],
    };

    createConversation(newConversationData, {
      onSuccess: newConversation => {
        onOpenNewConversation(newConversation.id);
      },
      onError: error => {
        toast.error('Failed to start conversation. Please try again.');
        console.error('Error creating conversation:', error);
      },
    });
  };

  return {
    handleSendMessage,
    isPending,
  };
}

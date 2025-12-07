import { createConversation } from '@/services/communication/chatService.ts';
import type { NewConversationDto } from '@/model/chat/conversation.ts';

export const conversationMutations = {
  create: () =>
    ({
      mutationFn: (newConversation: NewConversationDto) =>
        createConversation(newConversation),
    }) as const,
};

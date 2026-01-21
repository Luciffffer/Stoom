import {
  createConversation,
  leaveConversation,
} from '@/services/communication/chatService.ts';
import type { NewConversationDto } from '@/model/chat/conversation.ts';

export const conversationMutations = {
  create: () =>
    ({
      mutationFn: (newConversation: NewConversationDto) =>
        createConversation(newConversation),
    }) as const,
  leaveConversation: () => ({
    mutationFn: (userId: string, conversationId: string) =>
      leaveConversation(userId, conversationId),
  }),
};

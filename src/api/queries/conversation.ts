import { conversationKey } from '@/api/keys/conversation.ts';
import {
  getAllConversations,
  getConversationById,
  getMessagesByConversationId,
} from '@/services/communication/chatService.ts';

export const conversationQueries = {
  all: () =>
    ({
      queryKey: conversationKey.all,
      queryFn: () => {
        return getAllConversations();
      },
    }) as const,
  byId: (id: string) => ({
    queryKey: conversationKey.byId(id),
    queryFn: () => {
      return getConversationById(id);
    },
    enabled: !!id,
  }),
  messages: (id: string, limit: number) => ({
    queryKey: conversationKey.messages(id),
    queryFn: ({ pageParam }: { pageParam?: string }) =>
      getMessagesByConversationId(id, limit, pageParam),
  }),
};

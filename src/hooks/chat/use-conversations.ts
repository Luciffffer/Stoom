import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { conversationQueries } from '@/api/queries/conversation.ts';
import { conversationKey } from '@/api/keys/conversation.ts';
import { conversationMutations } from '@/api/mutations/conversation.ts';
import type { MessagesResponse } from '@/model/chat/messagesResponse.tsx';
import { getMessagesByConversationId } from '@/services/communication/chatService.ts';
import type { Message } from '@/model/chat/message.ts';

export function useConversations() {
  const { data: conversations, ...restQuery } = useQuery(
    conversationQueries.all()
  );

  return {
    ...restQuery,
    conversations,
  };
}

export function useConversation(id: string) {
  const { data: conversation, ...restQuery } = useQuery(
    conversationQueries.byId(id)
  );

  return {
    ...restQuery,
    conversation,
  };
}

export function useCreateConversation() {
  const queryClient = useQueryClient();

  return useMutation({
    // Use the definition from conversationMutations
    ...conversationMutations.create(),

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: conversationKey.all,
      });
    },
  });
}

export function useConversationMessages(
  conversationId: string,
  limit = 10
): {
  messages: Message[];
  hasMore: boolean;
  fetchOlderMessages: () => Promise<void>;
  nexctCursor: string | null;
  isLoading: boolean;
} {
  const queryClient = useQueryClient();

  const query = useQuery({
    queryKey: conversationKey.messages(conversationId),
    queryFn: () => getMessagesByConversationId(conversationId, limit),
    enabled: !!conversationId,
  });

  // Manually fetch older messages
  const fetchOlderMessages = async () => {
    if (!query.data?.nextCursor) return;
    console.log(
      'fetchOlderMessages called with cursor:',
      query.data.nextCursor
    );

    const older = await getMessagesByConversationId(
      conversationId,
      limit,
      query.data.nextCursor
    );

    queryClient.setQueryData<MessagesResponse>(
      conversationKey.messages(conversationId),
      currentData => ({
        messages: [...older.messages, ...(currentData?.messages ?? [])],
        hasMore: older.hasMore,
        nextCursor: older.nextCursor,
      })
    );
  };

  return {
    messages: query.data?.messages ?? [],
    hasMore: query.data?.hasMore ?? false,
    nexctCursor: query.data?.nextCursor ?? null,
    fetchOlderMessages,
    isLoading: query.isLoading,
  };
}

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { conversationQueries } from '@/api/queries/conversation.ts';
import { conversationKey } from '@/api/keys/conversation.ts';
import { conversationMutations } from '@/api/mutations/conversation.ts';
import type { MessagesResponse } from '@/model/chat/messagesResponse.tsx';
import { getMessagesByConversationId } from '@/services/communication/chatService.ts';
import type { Message } from '@/model/chat/message.ts';
import { useCallback, useState } from 'react';

export function useConversations() {
  const { data: conversations, ...restQuery } = useQuery(
    conversationQueries.all()
  );

  return {
    ...restQuery,
    conversations,
  };
}

export function useConversation(id?: string) {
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
  limit = 15
): {
  messages: Message[];
  hasMore: boolean;
  fetchOlderMessages: () => Promise<void>;
  nextCursor: string | null;
  isLoading: boolean;
  isError: boolean;
  isFetchingMore: boolean;
} {
  const queryClient = useQueryClient();
  const [isFetchingMore, setIsFetchingMore] = useState(false);

  const query = useQuery(conversationQueries.messages(conversationId, limit));

  const fetchOlderMessages = useCallback(async () => {
    const currentData = queryClient.getQueryData<MessagesResponse>(
      conversationKey.messages(conversationId)
    );

    if (!currentData?.nextCursor || isFetchingMore) return;

    setIsFetchingMore(true);
    try {
      const older = await getMessagesByConversationId(
        conversationId,
        limit,
        currentData.nextCursor
      );

      queryClient.setQueryData<MessagesResponse>(
        conversationKey.messages(conversationId),
        prev => ({
          messages: [...older.messages, ...(prev?.messages ?? [])],
          hasMore: older.hasMore,
          nextCursor: older.nextCursor,
        })
      );
    } finally {
      setIsFetchingMore(false);
    }
  }, [conversationId, limit, isFetchingMore, queryClient]);

  return {
    messages: query.data?.messages ?? [],
    hasMore: query.data?.hasMore ?? false,
    nextCursor: query.data?.nextCursor ?? null,
    fetchOlderMessages,
    isLoading: query.isLoading,
    isError: query.isError,
    isFetchingMore,
  };
}

export function useLeaveConversation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      userId,
      conversationId,
    }: {
      userId: string;
      conversationId: string;
    }) =>
      conversationMutations
        .leaveConversation()
        .mutationFn(userId, conversationId),

    onSuccess: (
      _,
      { conversationId }: { userId: string; conversationId: string }
    ) => {
      queryClient.invalidateQueries({
        queryKey: conversationKey.byId(conversationId),
      });
      queryClient.invalidateQueries({ queryKey: conversationKey.all });
    },
  });
}

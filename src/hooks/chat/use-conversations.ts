import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { conversationQueries } from '@/api/queries/conversation.ts';
import { conversationKey } from '@/api/keys/conversation.ts';
import { conversationMutations } from '@/api/mutations/conversation.ts';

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

export function useConversationMessages(id: string) {
  const { data: messages, ...restQuery } = useQuery(
    conversationQueries.messages(id)
  );

  return {
    ...restQuery,
    messages,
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

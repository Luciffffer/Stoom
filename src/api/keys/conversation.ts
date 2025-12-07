const CONVERSATION = 'conversations' as const;

export const conversationKey = {
  all: [CONVERSATION] as const,
  byId: (id: string) => [...conversationKey.all, id] as const,
  messages: (id: string) => [...conversationKey.byId(id), 'messages'] as const,
};

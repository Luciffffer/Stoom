const CONVERSATION = 'conversations' as const;

export const conversationKey = {
  all: [CONVERSATION] as const,
  byId: (id: string) => [...conversationKey.all, id] as const,
  messages: (id: string, cursor?: string) =>
    [...conversationKey.byId(id), cursor, 'messages'] as const,
};

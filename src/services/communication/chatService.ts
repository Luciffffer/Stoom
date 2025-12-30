import api from '@/lib/api.ts';
import type {
  Conversation,
  NewConversationDto,
} from '@/model/chat/conversation.ts';
import type { MessagesResponse } from '@/model/chat/messagesResponse.tsx';

export async function getAllConversations() {
  const { data: conversations } =
    await api.get<Conversation[]>(`/conversations`);
  return conversations;
}

export async function getConversationById(id: string) {
  const { data: conversation } = await api.get<Conversation>(
    `/conversations/${id}`
  );
  return conversation;
}

export const getMessagesByConversationId = async (
  id: string,
  limit?: number,
  cursor?: string
): Promise<MessagesResponse> => {
  const params = new URLSearchParams();
  if (limit) params.append('limit', limit.toString());
  if (cursor) params.append('beforeMessageId', cursor);

  const { data } = await api.get<MessagesResponse>(
    `/conversations/${id}/messages?${params.toString()}`
  );

  return data;
};

export async function createConversation(
  newConversation: NewConversationDto
): Promise<Conversation> {
  const { data: conversation } = await api.post<Conversation>(
    `/conversations`,
    newConversation
  );
  return conversation;
}

export async function leaveConversation(
  userId: string,
  conversationId: string
) {
  await api.delete(`/conversations/${conversationId}/participants/${userId}`);
}

import api from '@/lib/api.ts';
import type {
  Conversation,
  NewConversationDto,
} from '@/model/chat/conversation.ts';
import type { Message } from '@/model/chat/message.ts';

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
  id: string
): Promise<Message[]> => {
  const { data } = await api.get(`/conversations/${id}/messages`);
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

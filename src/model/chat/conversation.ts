import type { ChatUser } from '@/model/chat/ChatUser.ts';

export type ConversationType = 'DIRECT' | 'GROUP';

export interface Conversation {
  id: string;
  participants: ChatUser[];
  type: ConversationType;
  created: string;
}

export interface NewConversationDto {
  type: 'DIRECT' | 'GROUP';
  participantIds: string[];
}

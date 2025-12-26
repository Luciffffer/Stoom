import type { ChatUser } from '@/model/chat/ChatUser.ts';

export type ConversationType = 'DIRECT' | 'GROUP' | 'AIBOT';

export interface Conversation {
  id: string;
  participants: ChatUser[];
  type: ConversationType;
  created: string;
  gameId?: string;
  gameTitle?: string;
  gameCoverImageUrl?: string;
}

export interface NewConversationDto {
  type: 'DIRECT' | 'GROUP' | 'AIBOT';
  participantIds: string[];
}

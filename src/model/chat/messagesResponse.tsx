import type { Message } from '@/model/chat/message.ts';

export interface MessagesResponse {
  messages: Message[];
  hasMore: boolean;
  nextCursor: string | null;
}

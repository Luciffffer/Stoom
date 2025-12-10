import type { ChatUser } from '@/model/chat/ChatUser.ts';
import type { Message } from '@/model/chat/message.ts';
import type { Conversation } from '@/model/chat/conversation.ts';
import type { User } from '@/model/user.ts';

export function getOtherParticipant(
  participants: ChatUser[] | undefined,
  loggedInUserId: string | undefined
): ChatUser[] {
  if (!participants || !loggedInUserId) {
    return [];
  }
  return participants.filter(p => p.id !== loggedInUserId);
}

export function formatMessageTime(dateInput: string | Date): string {
  const date = new Date(dateInput);
  const now = new Date();

  // Check if the date is today
  const isToday =
    date.getDate() === now.getDate() &&
    date.getMonth() === now.getMonth() &&
    date.getFullYear() === now.getFullYear();

  if (isToday) {
    // Format: "15:00" (or "3:00 PM" depending on locale)
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  // Format: "10/05/2023, 15:00" (or "10/5/2023, 3:00 PM")
  const formatter = new Intl.DateTimeFormat('en-GB', {
    // 'en-GB' typically uses DD/MM/YYYY and 24-hour time
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23', // Ensures 24-hour format (e.g., 15:00 instead of 3 PM)
  });

  // Manually replace slashes with the desired separator if needed,
  return formatter.format(date);
}

const mapUserToChatUser = (user: User): ChatUser => ({
  id: user.id,
  username: user.username,
  avatarUrl: user.profile?.avatarUrl || '',
});

export interface MessageGroup {
  user: ChatUser;
  messages: Message[];
}

/**
 * Groups messages from the same sender within a 15-minute threshold.
 */
export const groupMessages = (
  messages: Message[],
  conversation: Conversation,
  loggedInUser: User
): MessageGroup[] => {
  const groups: MessageGroup[] = [];
  const TIME_THRESHOLD = 15 * 60 * 1000; // 15 minutes in milliseconds

  for (const msg of messages) {
    const lastGroup = groups[groups.length - 1];

    // 1. Determine if the message belongs to the previous group
    const isSameUser = lastGroup && lastGroup.user.id === msg.senderId;
    let isWithinTime = false;

    if (isSameUser) {
      const lastMessageTime = new Date(
        lastGroup.messages.at(-1)!.sentAt
      ).getTime();
      const currentMessageTime = new Date(msg.sentAt).getTime();
      isWithinTime = currentMessageTime - lastMessageTime < TIME_THRESHOLD;
    }

    if (isSameUser && isWithinTime) {
      lastGroup.messages.push(msg);
    } else {
      let sender: ChatUser;

      if (msg.senderId === loggedInUser.id) {
        sender = mapUserToChatUser(loggedInUser);
      } else {
        sender = conversation.participants?.find(
          p => p.id === msg.senderId
        ) || {
          id: msg.senderId,
          username: 'Unknown User',
          avatarUrl: '',
        };
      }

      groups.push({
        user: sender,
        messages: [msg],
      });
    }
  }

  return groups;
};

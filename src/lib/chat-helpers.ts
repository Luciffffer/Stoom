import type { ChatUser } from '@/model/chat/chatUser.ts';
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
  avatarFrameUrl: user.avatarFrameUrl || '',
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
  const TIME_THRESHOLD = 15 * 60 * 1000; // 15 minutes

  for (const msg of messages) {
    const lastGroup = groups[groups.length - 1];

    const isSameUser = lastGroup?.user.id === msg.senderId;
    const isWithinTime =
      isSameUser &&
      new Date(msg.sentAt).getTime() -
        new Date(lastGroup.messages.at(-1)!.sentAt).getTime() <
        TIME_THRESHOLD;

    if (isSameUser && isWithinTime) {
      lastGroup.messages.push(msg);
    } else {
      groups.push({
        user: getSender(msg.senderId, loggedInUser, conversation),
        messages: [msg],
      });
    }
  }

  return groups;
};

export const getSender = (
  senderId: string,
  loggedInUser: User,
  conversation: Conversation
): ChatUser => {
  // If the conversation is with an AI bot
  if (conversation.type === 'AIBOT' && senderId !== loggedInUser.id) {
    return {
      id: senderId,
      username: 'Chatbot',
      avatarUrl: '/img/chatbot-avatar.png',
      avatarFrameUrl: '',
    };
  }

  // If the message is from the logged-in user
  if (senderId === loggedInUser.id) {
    return mapUserToChatUser(loggedInUser);
  }

  // Otherwise, find the participant or fallback
  return (
    conversation.participants?.find(p => p.id === senderId) || {
      id: senderId,
      username: 'Unknown User',
      avatarUrl: '',
      avatarFrameUrl: '',
    }
  );
};

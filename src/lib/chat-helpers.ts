import type { ChatUser } from '@/model/chat/ChatUser.ts';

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

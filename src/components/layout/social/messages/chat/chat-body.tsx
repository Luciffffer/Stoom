import { useEffect, useRef, useMemo } from 'react';
import type { Message } from '@/model/chat/message.ts';
import type { Conversation } from '@/model/chat/conversation.ts';
import { MessageCard } from '@/components/layout/social/messages/chat/message-card.tsx';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import type { User } from '@/model/user.ts';

interface ChatBodyProps {
  messages?: Message[];
  conversation: Conversation;
  loggedInUser: User;
}

export function ChatBody({
  messages,
  conversation,
  loggedInUser,
}: ChatBodyProps) {
  const chatBodyRef = useRef<HTMLDivElement>(null);

  // Group messages logic
  const groupedMessages = useMemo(() => {
    if (!messages) return [];

    const groups: { user: ChatUser; messages: Message[] }[] = [];
    const TIME_THRESHOLD = 15 * 60 * 1000; // 15 minutes

    messages.forEach(msg => {
      const lastGroup = groups[groups.length - 1];

      // Check if same user AND within time threshold
      const isSameUser = lastGroup && lastGroup.user.id === msg.senderId;
      const isWithinTime =
        lastGroup &&
        new Date(msg.sentAt).getTime() -
          new Date(
            lastGroup.messages[lastGroup.messages.length - 1].sentAt
          ).getTime() <
          TIME_THRESHOLD;

      if (isSameUser && isWithinTime) {
        // Add to existing block
        lastGroup.messages.push(msg);
      } else {
        let sender: ChatUser;

        if (msg.senderId === loggedInUser.id) {
          // Map the complex 'User' object to the simpler 'ChatUser' shape
          sender = {
            id: loggedInUser.id,
            username: loggedInUser.username,
            // Access avatar from the nested profile, provide fallback if undefined
            avatarUrl: loggedInUser.profile?.avatarUrl || '',
          };
          console.log('mapped sender for loggedInUser:', sender);
          console.log('loggedInUser object:', loggedInUser);
          console.log("logged in profile's avatarUrl:", loggedInUser.profile);
        } else {
          // Find the participant or use a fallback
          sender = conversation.participants?.find(
            p => p.id === msg.senderId
          ) || {
            id: msg.senderId,
            username: 'Unknown',
            avatarUrl: '', // Ensure fallback has all ChatUser props
          };
        }

        // Create new block
        groups.push({
          user: sender,
          messages: [msg],
        });
      }
    });

    return groups;
  }, [messages, loggedInUser, conversation]);

  // Auto-scroll to bottom
  useEffect(() => {
    if (chatBodyRef.current) {
      chatBodyRef.current.scrollTop = chatBodyRef.current.scrollHeight;
    }
  }, [groupedMessages]);

  if (!messages || messages.length === 0) {
    return (
      <div className="flex flex-col h-full  px-3 overflow-y-scroll">
        <div className="flex-grow flex items-center justify-center">
          <p className="text-foreground text-md">
            No messages yet. Start the conversation!
          </p>
        </div>
      </div>
    );
  }

  return (
    <div
      ref={chatBodyRef}
      className="flex flex-col h-full gap-4 pr-3 py-4 overflow-y-auto"
    >
      {groupedMessages.map((group, index) => (
        <MessageCard
          key={`${group.user.id}-${index}`}
          user={group.user}
          messages={group.messages}
        />
      ))}
    </div>
  );
}

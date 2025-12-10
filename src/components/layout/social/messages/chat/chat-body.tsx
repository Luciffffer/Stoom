import { useEffect, useRef, useMemo, useState } from 'react';
import type { Message } from '@/model/chat/message.ts';
import type { Conversation } from '@/model/chat/conversation.ts';
import { MessageCard } from '@/components/layout/social/messages/chat/message-card.tsx';
import type { User } from '@/model/user.ts';
import { groupMessages, type MessageGroup } from '@/lib/chat-helpers.ts';
import { Spinner } from '@/components/ui/spinner.tsx';

interface ChatBodyProps {
  messages?: Message[];
  conversation: Conversation;
  loggedInUser: User;
  shouldShowSpinner?: boolean;
  shouldShowSkeleton?: boolean;
  hasMore?: boolean;
  nextCursor?: string | null;
  loadMoreMessages?: () => void;
}

export function ChatBody({
  messages,
  conversation,
  loggedInUser,
  shouldShowSpinner,
  shouldShowSkeleton,
  nextCursor,
  hasMore,
  loadMoreMessages,
}: ChatBodyProps) {
  const chatBodyRef = useRef<HTMLDivElement>(null);

  // prevent multiple fetch triggers
  const [isFetchingMore, setIsFetchingMore] = useState(false);

  // restore scroll when older messages load
  const prevScrollHeight = useRef<number | null>(null);

  const groupedMessages = useMemo(() => {
    if (!messages || messages.length === 0) return [];

    return groupMessages(messages, conversation, loggedInUser);
  }, [messages, conversation, loggedInUser]);

  // Auto-scroll to bottom only on NEW messages, not older fetches
  useEffect(() => {
    if (!chatBodyRef.current) return;

    const el = chatBodyRef.current;

    // Auto-scroll to bottom only on new messages
    if (!prevScrollHeight.current) {
      el.scrollTop = el.scrollHeight;
      return;
    }

    // Restore scroll after prepending older messages
    const previousScrollHeight = prevScrollHeight.current;
    const scrollDiff = el.scrollHeight - previousScrollHeight;
    el.scrollTop += scrollDiff;

    prevScrollHeight.current = null;
  }, [groupedMessages]);

  const lastCursorRef = useRef<string | null>(null);

  useEffect(() => {
    const el = chatBodyRef.current;
    if (!el || !loadMoreMessages || !hasMore) return;

    const handleScroll = () => {
      if (isFetchingMore) return;

      const nearTop = el.scrollTop < 120;
      if (!nearTop) return;

      // Prevent fetching with same cursor
      if (nextCursor && lastCursorRef.current === nextCursor) return;

      setIsFetchingMore(true);
      prevScrollHeight.current = el.scrollHeight;
      lastCursorRef.current = nextCursor ?? null;

      Promise.resolve(loadMoreMessages()).finally(() => {
        setIsFetchingMore(false);
      });
    };

    el.addEventListener('scroll', handleScroll);
    return () => el.removeEventListener('scroll', handleScroll);
  }, [messages, hasMore, isFetchingMore, loadMoreMessages]);

  const renderMessageList = (
    groups: MessageGroup[],
    isSkeleton: boolean = false
  ) => (
    <div
      ref={chatBodyRef}
      className="flex flex-col h-full gap-4 pr-3 py-4 overflow-y-auto"
    >
      {hasMore && !isSkeleton && (
        <button
          className="text-muted-foreground text-sm"
          onClick={loadMoreMessages}
        >
          Load more
        </button>
      )}

      {groups.map((group, index) => (
        <MessageCard
          key={isSkeleton ? `skeleton-${index}` : `${group.user.id}-${index}`}
          user={group.user}
          messages={group.messages}
          shouldShowSkeleton={isSkeleton}
        />
      ))}
    </div>
  );

  if (shouldShowSkeleton) {
    return renderMessageList(SKELETON_GROUPS, true);
  }

  if (shouldShowSpinner) {
    return (
      <div className="flex flex-col h-full gap-3 justify-center items-center">
        <Spinner className="w-10 h-10 text-muted-foreground" />
        <p className="text-muted-foreground text-sm">
          Disconnected, trying to reconnect
        </p>
      </div>
    );
  }

  if (!messages || messages.length === 0) {
    return (
      <div className="flex flex-col h-full px-3 overflow-y-scroll">
        <div className="flex-grow flex items-center justify-center">
          <p className="text-muted-foreground text-md">
            No messages yet. Start the conversation!
          </p>
        </div>
      </div>
    );
  }

  return renderMessageList(groupedMessages);
}

const SKELETON_GROUPS: MessageGroup[] = [
  {
    user: { id: 'skel-1', username: 'Loading User A', avatarUrl: '' },
    messages: [],
  },
  {
    user: { id: 'skel-2', username: 'Loading User B', avatarUrl: '' },
    messages: [],
  },
  {
    user: { id: 'skel-1', username: 'Loading User A', avatarUrl: '' },
    messages: [],
  },
  {
    user: { id: 'skel-2', username: 'Loading User B', avatarUrl: '' },
    messages: [],
  },
  {
    user: { id: 'skel-1', username: 'Loading User A', avatarUrl: '' },
    messages: [],
  },
];

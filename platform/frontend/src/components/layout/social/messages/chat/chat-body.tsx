import { useEffect, useRef, useMemo } from 'react';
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
  isFetchingMore?: boolean;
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
  isFetchingMore,
}: ChatBodyProps) {
  const chatBodyRef = useRef<HTMLDivElement>(null);

  // restore scroll when older messages load
  const prevScrollHeight = useRef<number | null>(null);
  const lastCursorRef = useRef<string | null>(null);

  const groupedMessages = useMemo(() => {
    if (!messages || messages.length === 0) return [];

    return groupMessages(messages, conversation, loggedInUser);
  }, [messages, conversation, loggedInUser]);

  const scrollToBottom = () => {
    if (chatBodyRef.current) {
      chatBodyRef.current.scrollTop = chatBodyRef.current.scrollHeight;
    }
  };

  useEffect(() => {
    const el = chatBodyRef.current;
    if (!el) return;

    // Auto-scroll to bottom only on new messages
    if (!prevScrollHeight.current) {
      scrollToBottom();
      return;
    }

    // Restore scroll after prepending older messages
    const diff = el.scrollHeight - prevScrollHeight.current;
    el.scrollTop += diff;
    prevScrollHeight.current = null;
  }, [groupedMessages]);

  useEffect(() => {
    const el = chatBodyRef.current;
    if (!el || !loadMoreMessages || !hasMore) return;

    const handleScroll = () => {
      const nearTop = el.scrollTop < 120;
      if (!nearTop) return;

      // Prevent fetching with same cursor
      if (nextCursor && lastCursorRef.current === nextCursor) return;

      prevScrollHeight.current = el.scrollHeight;
      lastCursorRef.current = nextCursor ?? null;

      loadMoreMessages();
    };

    el.addEventListener('scroll', handleScroll);
    return () => el.removeEventListener('scroll', handleScroll);
  }, [messages, hasMore, loadMoreMessages, nextCursor]);

  const gameStartedMessage = () => {
    return (
      <div className="flex flex-col items-center gap-3 p-3 self-center">
        <img
          src={conversation.gameCoverImageUrl}
          alt={conversation.gameTitle}
          className="w-10 h-10 rounded-md object-cover"
        />
        <span className="font-medium text-muted-foreground">
          {conversation.gameTitle} started
        </span>
      </div>
    );
  };

  const renderMessageList = (
    groups: MessageGroup[],
    isSkeleton: boolean = false
  ) => (
    <div
      ref={chatBodyRef}
      className="flex flex-col h-full gap-4 pr-3 py-4 overflow-y-auto "
    >
      {isFetchingMore && !isSkeleton && (
        <div className="flex py-3 justify-center">
          <Spinner className="w-6 h-6 text-muted-foreground" />
        </div>
      )}

      {conversation.gameTitle &&
        conversation.gameCoverImageUrl &&
        gameStartedMessage()}

      {!isFetchingMore &&
        !isSkeleton &&
        (hasMore ? (
          <button
            className="text-muted-foreground text-sm"
            onClick={loadMoreMessages}
          >
            Load more
          </button>
        ) : (
          <p className="text-muted-foreground mb-4 text-sm text-center">
            No more messages
          </p>
        ))}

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
        {conversation.gameTitle &&
          conversation.gameCoverImageUrl &&
          gameStartedMessage()}
        <div className="flex-grow flex items-center justify-center">
          <p className="text-muted-foreground text-md text-center">
            No messages yet. Start the conversation!
          </p>
        </div>
      </div>
    );
  }

  return renderMessageList(groupedMessages);
}

const SKELETON_GROUPS = Array.from({ length: 5 }, (_, i) => ({
  user: {
    id: `skel-${i}`,
    username: `Loading User ${i + 1}`,
    avatarUrl: '',
    avatarFrameUrl: '',
  },
  messages: [],
}));

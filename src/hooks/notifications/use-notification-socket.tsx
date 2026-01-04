import { useContext, useEffect } from 'react';
import { useQueryClient, useMutation } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useNavigate } from 'react-router';
import { useWebSocket } from '@/context/websockets';
import SecurityContext from '@/context/security/security-context';
import { notificationKeys } from '@/api/keys/notification';
import { NotificationItem } from '@/components/layout/header/notification-item';
import type { Notification } from '@/model/notification';
import { useMarkAsRead } from '@/hooks/notifications/use-notifications';
import { useRespondFriendRequest } from '@/hooks/friends/use-friend-requests';
import { joinLobby } from '@/services/lobby/lobbyService';

export function useNotificationSocket() {
    const { isConnected, subscribe } = useWebSocket();
    const { loggedInUser } = useContext(SecurityContext);
    const queryClient = useQueryClient();
    const { mutate: markAsRead } = useMarkAsRead();
    const respondFriendRequestMutation = useRespondFriendRequest();
    const joinLobbyMutation = useMutation({ mutationFn: joinLobby });
    const navigate = useNavigate();

    useEffect(() => {
        if (!isConnected || !loggedInUser) return;

        const topic = `/topic/notifications.${loggedInUser.id}`;

        const unsubscribe = subscribe(topic, (message) => {
            try {
                const notification: Notification = JSON.parse(message.body);

                queryClient.invalidateQueries({ queryKey: notificationKeys.all });
                queryClient.invalidateQueries({ queryKey: notificationKeys.unreadCount() });

                toast.custom(
                    (t) => (
                        <div className="w-[356px] bg-background border rounded-lg shadow-lg overflow-hidden pointer-events-auto">
                            <NotificationItem
                                notification={notification}
                                onMarkAsRead={(id) => {
                                    markAsRead(id);
                                    toast.dismiss(t);
                                }}
                                onNavigate={(n) => {
                                    switch (n.type) {
                                        case 'GAME_ADDED':
                                            navigate(`/games/${n.relatedEntityId}`);
                                            break;
                                        case 'ACHIEVEMENT':
                                            navigate('/profile/achievements');
                                            break;
                                        case 'FRIEND_REQUEST':
                                            navigate('/friends');
                                            break;
                                    }
                                    toast.dismiss(t);
                                }}
                                onAcceptFriendRequest={(reqId) => {
                                    respondFriendRequestMutation.mutate(
                                        { requestId: reqId, status: 'ACCEPTED' },
                                        {
                                            onSuccess: () => {
                                                markAsRead(notification.id);
                                                toast.dismiss(t);
                                            },
                                        }
                                    );
                                }}
                                onRejectFriendRequest={(reqId) => {
                                    respondFriendRequestMutation.mutate(
                                        { requestId: reqId, status: 'REJECTED' },
                                        {
                                            onSuccess: () => {
                                                markAsRead(notification.id);
                                                toast.dismiss(t);
                                            },
                                        }
                                    );
                                }}
                                isFriendRequestPending={respondFriendRequestMutation.isPending}
                                onJoinLobby={(inviteCode) => {
                                    joinLobbyMutation.mutate(inviteCode, {
                                        onSuccess: (lobby) => {
                                            markAsRead(notification.id);
                                            toast.dismiss(t);
                                            navigate(`/games/${lobby.gameId}/lobby`);
                                        },
                                    });
                                }}
                                isLobbyJoinPending={joinLobbyMutation.isPending}
                                showActions={true}
                            />
                        </div>
                    ),
                    {
                        duration: 5000,
                        position: 'top-right',
                    }
                );
            } catch (error) {
                console.error('Failed to parse specific notification message:', error);
            }
        });

        return () => {
            if (unsubscribe) {
                unsubscribe.unsubscribe();
            }
        };
    }, [isConnected, loggedInUser, queryClient, subscribe, markAsRead, navigate, respondFriendRequestMutation, joinLobbyMutation]);
}


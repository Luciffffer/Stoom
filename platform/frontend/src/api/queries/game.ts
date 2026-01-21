import api from '@/lib/api';
import type { Game } from '@/model/game';
import { gameKeys } from '../keys/game';
import { doesUserOwnGame } from '@/services/order/orderService.ts';
import type { UseQueryOptions } from '@tanstack/react-query';
import type { Leaderboard } from '@/model/leaderboard';

export const gameQueries = {
  all: (): UseQueryOptions<Game[]> => ({
    queryKey: gameKeys.all,
    queryFn: async (): Promise<Game[]> => {
      const { data } = await api.get<Game[]>('/games');
      return data;
    },
  }),

  byId: (id: string, enabled?: boolean): UseQueryOptions<Game> => ({
    queryKey: gameKeys.byId(id),
    queryFn: async (): Promise<Game> => {
      const { data } = await api.get<Game>(`/games/${id}`);
      return data;
    },
    enabled: enabled,
  }),

  search: (
    params: {
      query?: string;
      categories?: string[];
      sort?: string;
      favouriteCategory?: boolean;
    },
    options?: { enabled?: boolean }
  ): UseQueryOptions<Game[]> => ({
    queryKey: gameKeys.search(params),
    queryFn: async (): Promise<Game[]> => {
      const { data } = await api.get<Game[]>('/games/search', { params });
      return data;
    },
    enabled: options?.enabled ?? true,
  }),

  ownership: (gameId: string) => ({
    queryKey: gameKeys.ownership(gameId),
    queryFn: async () => {
      return doesUserOwnGame(gameId as string);
    },
  }),

  Leaderboard: (
    gameId: string,
    params: {
      limit: number
      offset: number
    }
  ): UseQueryOptions<Leaderboard> => ({
    queryKey: gameKeys.leaderboard(gameId, params),
    queryFn: async () => {
      const { data } = await api.get<Leaderboard>(`/games/${gameId}/leaderboard`, { params });
      return data;
    },
  })
};

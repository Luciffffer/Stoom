import api from '@/lib/api';
import type { Game } from '@/model/game';
import { gameKeys } from '../keys/game';
import axios from 'axios';
import { doesUserOwnGame } from '@/services/order/orderService.ts';

export const gameQueries = {
  all: () => ({
    queryKey: gameKeys.all,
    queryFn: async (): Promise<Game[]> => {
      const { data } = await api.get<Game[]>('/games');
      return data;
    },
  }),
  byId: (id: string) => ({
    queryKey: gameKeys.byId(id),
    queryFn: async (): Promise<Game> => {
      const { data } = await api.get<Game>(`/games/${id}`);
      return data;
    },
  }),
  search: (params: {
    query?: string;
    categories?: string[];
    sort?: string;
  }) => ({
    queryKey: gameKeys.search(params),
    queryFn: async (): Promise<Game[]> => {
      const { data } = await api.get<Game[]>('/games/search', { params });
      return data;
    },
  }),
  ownership: (gameId: string) => ({
    queryKey: gameKeys.ownership(gameId),
    queryFn: async () => {
      return doesUserOwnGame(gameId as string);
    },
  }),
};

import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createOrder } from '@/services/order/orderService.ts';
import { orderKeys } from '@/api/keys/order.ts';
import { gameKeys } from '@/api/keys/game.ts';

export function useCreateOrder() {
  const queryClient = useQueryClient();

  const { mutate, isPending, isError } = useMutation({
    mutationFn: (gameId: string) => createOrder(gameId),
    onSuccess: (_, gameId) => {
      queryClient.invalidateQueries({ queryKey: orderKeys.all });
      queryClient.invalidateQueries({ queryKey: gameKeys.ownership(gameId) });
    },
  });

  return {
    isPending,
    isError,
    createOrder: mutate,
  };
}

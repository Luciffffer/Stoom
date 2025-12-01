import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createOrder } from '@/services/order/orderService.ts';
import { orderKeys } from '@/api/keys/order.ts';

export function useCreateOrder() {
  const queryClient = useQueryClient();

  const { mutate, isPending, isError } = useMutation({
    mutationFn: (gameId: string) => createOrder(gameId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: orderKeys.all });
    },
  });

  return {
    isPending,
    isError,
    createOrder: mutate,
  };
}

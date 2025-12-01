import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createOrder } from '@/services/order/orderService.ts';

export function useCreateOrder() {
  const queryClient = useQueryClient();

  const { mutate, isPending, isError } = useMutation({
    mutationFn: (gameId: string) => createOrder(gameId),
    onSuccess: data => {
      // Invalidate queries so the controls list refreshes
      queryClient.invalidateQueries({ queryKey: ['orders'] });
    },
  });

  return {
    isPending,
    isError,
    createOrder: mutate,
  };
}

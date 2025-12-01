import { orderKeys } from '@/api/keys/order.ts';
import { getOrderById } from '@/services/order/orderService.ts';

export const orderQueries = {
  byId: (orderId: string) =>
    ({
      queryKey: orderKeys.byId(orderId),
      queryFn: () => {
        return getOrderById(orderId as string);
      },
      enabled: !!orderId,
    }) as const,
};

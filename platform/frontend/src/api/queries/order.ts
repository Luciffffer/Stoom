import { orderKeys } from '@/api/keys/order.ts';
import { getOrderById, getOrders } from '@/services/order/orderService.ts';

export const orderQueries = {
  all: (enabled: boolean = true) => ({
    queryKey: orderKeys.all,
    queryFn: () => {
      return getOrders();
    },
    enabled: enabled,
  }),
  byId: (orderId: string) =>
    ({
      queryKey: orderKeys.byId(orderId),
      queryFn: () => {
        return getOrderById(orderId as string);
      },
      enabled: !!orderId,
    }) as const,
};

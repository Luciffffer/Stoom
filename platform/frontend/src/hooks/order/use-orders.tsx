import { useQuery } from '@tanstack/react-query';
import { orderQueries } from '@/api/queries/order.ts';

export function useOrders(enabled: boolean = true) {
  const { data: orders, ...restQuery } = useQuery(orderQueries.all(enabled));

  return {
    ...restQuery,
    orders,
  };
}

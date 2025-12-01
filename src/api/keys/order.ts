const ORDER = 'orders' as const;

export const orderKeys = {
  all: [ORDER] as const,
  byId: (orderId: string) => [...orderKeys.all, orderId] as const,
};

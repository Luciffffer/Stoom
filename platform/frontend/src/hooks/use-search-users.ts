import { useQuery } from '@tanstack/react-query';
import { userKeys } from '@/api/keys/user';
import { searchUsers } from '@/services/user/userService';

export function useSearchUsers(query: string) {
    const { data: users, isLoading, isError } = useQuery({
        queryKey: userKeys.search(query),
        queryFn: () => searchUsers(query),
        enabled: query.length >= 2, // Only search when query is at least 2 characters
    });

    return {
        users: users ?? [],
        isLoading,
        isError,
    };
}

const LIBRARY = 'library' as const;

export const libraryKeys = {
  all: [LIBRARY] as const,
  search: (params: {
    query?: string;
    categories?: string[];
    sort?: string;
    favouriteCategory?: boolean;
  }) => [...libraryKeys.all, 'search', params] as const,
};

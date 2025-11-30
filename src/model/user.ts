export type User = {
  id: string;
  email?: string;
  username: string;
  firstName: string;
  lastName: string;
  roles: string[];
  profile?: Profile;
};

export type Profile = {
  avatarUrl: string;
  bio: string;
  bannerUrl: string;
  achievementsVisibility: 'PUBLIC' | 'PRIVATE';
  favouritesVisibility: 'PUBLIC' | 'PRIVATE';
};

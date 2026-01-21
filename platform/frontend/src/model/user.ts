export type User = {
  id: string;
  email?: string;
  username: string;
  firstName: string;
  lastName: string;
  roles: string[];
  profile?: Profile;
  tokenBalance: number;
  avatarFrameUrl?: string;
  inAppNotificationsEnabled: boolean;
  emailNotificationsEnabled: boolean;
};

export type UserSettingsData = {
  email: string;
  username: string;
  firstName: string;
  lastName: string;
  favouritesVisibility: 'PUBLIC' | 'FRIENDS' | 'PRIVATE';
  achievementsVisibility: 'PUBLIC' | 'FRIENDS' | 'PRIVATE';
  inAppNotificationsEnabled: boolean;
  emailNotificationsEnabled: boolean;
};

export type Profile = {
  avatarUrl: string;
  bio: string;
  bannerUrl: string;
  achievementsVisibility: 'PUBLIC' | 'FRIENDS' | 'PRIVATE';
  favouritesVisibility: 'PUBLIC' | 'FRIENDS' | 'PRIVATE';
};

export type RelationshipStatus = 'NONE' | 'FRIEND' | 'REQUEST_SENT' | 'REQUEST_RECEIVED';

export type SearchUser = {
  id: string;
  username: string;
  avatarUrl?: string;
  avatarFrameUrl?: string;
  relationshipStatus: RelationshipStatus;
  friendRequestId?: string;
};

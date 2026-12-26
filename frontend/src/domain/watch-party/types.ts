export type WatchPartyAttendee = {
  userId: number;
  displayName: string;
};

export type WatchPartyMessage = {
  id: number;
  userId: number;
  authorName: string;
  body: string;
  createdAt: string | null;
};

export type WatchParty = {
  id: number;
  movieTitle: string;
  description: string | null;
  startsAt: string;
  hostUserId: number;
  hostName: string;
  isHost: boolean;
  isAttending: boolean;
  attendees: WatchPartyAttendee[];
  messages: WatchPartyMessage[];
  createdAt: string | null;
};

export type CreateWatchPartyPayload = {
  movieTitle: string;
  description?: string;
  startsAt: string;
};

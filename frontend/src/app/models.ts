export interface Country {
  code: string;
  name: string;
  flag: string;
  postCount: number;
  unlocked: boolean;
  greenCount: number;
}

export interface Comment {
  id: number;
  postId: number;
  author: string;
  text: string;
  createdAt: string;
}

export interface Transport {
  mode: string;
  label: string;
  emoji: string;
  green: boolean;
}

export interface Post {
  id: number;
  author: string;
  title: string;
  content: string;
  transport: Transport;
  createdAt: string;
  likeCount: number;
  comments: Comment[];
}

export interface CreatePost {
  title: string;
  content: string;
  transportMode: string;
}

export interface CreateComment {
  text: string;
}

export interface User {
  id: number;
  username: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface CountryStamp {
  code: string;
  name: string;
  flag: string;
  postCount: number;
  unlocked: boolean;
}

export interface UserProfile {
  username: string;
  unlockedCount: number;
  totalCountries: number;
  postCount: number;
  greenCount: number;
  countries: CountryStamp[];
}

export const TRANSPORT_OPTIONS = [
  { value: 'TRAIN', label: 'Train', emoji: '🚆', green: true },
  { value: 'BUS', label: 'Bus / car', emoji: '🚌', green: true },
  { value: 'BIKE', label: 'Vélo', emoji: '🚲', green: true },
  { value: 'WALK', label: 'À pied', emoji: '🚶', green: true },
  { value: 'CARPOOL', label: 'Covoiturage', emoji: '🚗', green: true },
  { value: 'FERRY', label: 'Ferry', emoji: '⛴️', green: false },
  { value: 'CAR', label: 'Voiture (solo)', emoji: '🚙', green: false },
  { value: 'PLANE', label: 'Avion', emoji: '✈️', green: false },
];

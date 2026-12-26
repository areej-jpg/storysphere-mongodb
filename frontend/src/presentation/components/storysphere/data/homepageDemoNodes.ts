import type { StoryNodeData } from '../types';

/**
 * Distributes points evenly on a unit sphere (Fibonacci lattice).
 */
export function fibonacciSpherePoint(index: number, total: number): [number, number, number] {
  const goldenAngle = Math.PI * (3 - Math.sqrt(5));
  const y = 1 - (index / Math.max(total - 1, 1)) * 2;
  const radiusAtY = Math.sqrt(1 - y * y);
  const theta = goldenAngle * index;
  const x = Math.cos(theta) * radiusAtY;
  const z = Math.sin(theta) * radiusAtY;
  return [x, y, z];
}

export function scaleToRadius(
  point: [number, number, number],
  radius: number,
): [number, number, number] {
  return [point[0] * radius, point[1] * radius, point[2] * radius];
}

/** Sample catalog nodes used only as the decorative homepage sphere effect. */
const rawStories: Omit<StoryNodeData, 'position'>[] = [
  {
    id: 'book-1',
    catalogId: 1,
    title: 'Dune',
    kind: 'book',
    creator: 'Frank Herbert',
    synopsis: 'A mythic desert epic of power, prophecy, and survival on Arrakis.',
  },
  {
    id: 'movie-1',
    catalogId: 1,
    title: 'Dune: Part Two',
    kind: 'movie',
    creator: 'Denis Villeneuve',
    synopsis: 'Paul Atreides joins the Fremen and walks the path toward destiny.',
  },
  {
    id: 'book-2',
    catalogId: 2,
    title: 'The Night Circus',
    kind: 'book',
    creator: 'Erin Morgenstern',
    synopsis: 'A magical circus opens only at night, binding two young illusionists.',
  },
  {
    id: 'movie-2',
    catalogId: 2,
    title: 'Arrival',
    kind: 'movie',
    creator: 'Denis Villeneuve',
    synopsis: 'A linguist races to decode an alien language that reshapes time itself.',
  },
  {
    id: 'book-3',
    catalogId: 3,
    title: 'Circe',
    kind: 'book',
    creator: 'Madeline Miller',
    synopsis: 'A witch’s exile becomes a story of agency, myth, and transformation.',
  },
  {
    id: 'movie-3',
    catalogId: 3,
    title: 'Blade Runner 2049',
    kind: 'movie',
    creator: 'Denis Villeneuve',
    synopsis: 'A new blade runner uncovers a secret that could unsettle society.',
  },
  {
    id: 'book-4',
    catalogId: 4,
    title: 'Project Hail Mary',
    kind: 'book',
    creator: 'Andy Weir',
    synopsis: 'A lone astronaut wakes with amnesia and a mission to save Earth.',
  },
  {
    id: 'movie-4',
    catalogId: 4,
    title: 'Pride & Prejudice',
    kind: 'movie',
    creator: 'Joe Wright',
    synopsis: 'A luminous adaptation of Austen’s dance of wit and misunderstanding.',
  },
  {
    id: 'book-5',
    catalogId: 5,
    title: 'Kindred',
    kind: 'book',
    creator: 'Octavia E. Butler',
    synopsis: 'A woman is pulled through time into the brutal past that shaped her.',
  },
  {
    id: 'movie-5',
    catalogId: 5,
    title: 'Little Women',
    kind: 'movie',
    creator: 'Greta Gerwig',
    synopsis: 'The March sisters chase art, love, and independence in wartime America.',
  },
  {
    id: 'book-6',
    catalogId: 6,
    title: 'Pride and Prejudice',
    kind: 'book',
    creator: 'Jane Austen',
    synopsis: 'Wit, misunderstanding, and romance among the Bennet sisters.',
  },
  {
    id: 'movie-6',
    catalogId: 6,
    title: 'Nomadland',
    kind: 'movie',
    creator: 'Chloé Zhao',
    synopsis: 'A woman reinvents home among the open roads of the American West.',
  },
];

const SURFACE_RADIUS = 1.85;

export const HOMEPAGE_DEMO_NODES: StoryNodeData[] = rawStories.map((story, index) => ({
  ...story,
  position: scaleToRadius(fibonacciSpherePoint(index, rawStories.length), SURFACE_RADIUS),
}));

export const SPHERE_RADIUS = SURFACE_RADIUS;

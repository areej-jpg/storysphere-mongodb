/**
 * Interactive 3D StorySphere (React Three Fiber + Drei).
 *
 * - `StorySphereViewer` — UI shell (lazy canvas + details panel)
 * - `scene/` — Canvas, lights, orbit controls, rotating shell, nodes
 * - `data/` — decorative homepage demo nodes on a Fibonacci sphere
 */
export { StorySphereViewer, layoutSphereNodes } from './StorySphereViewer';
export type { StoryNodeData, StorySphereMode } from './types';
export { storyNodePath } from './types';

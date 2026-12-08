class MinHeap {
  constructor() { this.items = []; }
  get size() { return this.items.length; }
  push(value) {
    const a = this.items;
    a.push(value);
    let i = a.length - 1;
    while (i > 0) {
      const p = (i - 1) >> 1;
      if (a[p].score <= value.score) break;
      a[i] = a[p];
      i = p;
    }
    a[i] = value;
  }
  pop() {
    const a = this.items;
    if (!a.length) return null;
    const first = a[0], last = a.pop();
    if (a.length) {
      let i = 0;
      while (true) {
        const left = i * 2 + 1, right = left + 1;
        if (left >= a.length) break;
        const child = right < a.length && a[right].score < a[left].score ? right : left;
        if (a[child].score >= last.score) break;
        a[i] = a[child];
        i = child;
      }
      a[i] = last;
    }
    return first;
  }
}

export class RoadNavigator {
  constructor({snapMeters = 9, maxSnapMeters = 180} = {}) {
    this.snapMeters = snapMeters;
    this.maxSnapMeters = maxSnapMeters;
    this.nodes = new Map();
    this.edges = new Map();
    this.version = 0;
  }
  key(x, z) { return Math.round(x / this.snapMeters) + ':' + Math.round(z / this.snapMeters); }
  addNode(x, z) {
    const key = this.key(x, z);
    if (!this.nodes.has(key)) {
      this.nodes.set(key, {key, x, z});
      this.edges.set(key, []);
    }
    return this.nodes.get(key);
  }
  build(anchors = []) {
    this.nodes.clear();
    this.edges.clear();
    for (const road of anchors) {
      const path = road.path || [];
      for (let i = 1; i < path.length; i++) {
        const a = path[i - 1], b = path[i], dx = b.x - a.x, dz = b.z - a.z;
        const len = Math.hypot(dx, dz);
        if (len < .5 || len > 1200) continue;
        const na = this.addNode(a.x, a.z), nb = this.addNode(b.x, b.z);
        if (na.key === nb.key) continue;
        this.edges.get(na.key).push({to: nb.key, cost: len});
        this.edges.get(nb.key).push({to: na.key, cost: len});
      }
    }
    this.version++;
    return this.nodes.size;
  }
  nearest(x, z) {
    let best = null, distance = Infinity;
    for (const node of this.nodes.values()) {
      const d = Math.hypot(node.x - x, node.z - z);
      if (d < distance) { distance = d; best = node; }
    }
    return best ? {node: best, distance} : null;
  }
  findRoute(start, end) {
    if (!this.nodes.size) return null;
    const a = this.nearest(start.x, start.z), b = this.nearest(end.x, end.z);
    if (!a || !b || a.distance > this.maxSnapMeters || b.distance > this.maxSnapMeters) return null;

    // A binary min-heap avoids repeatedly scanning every open A* node.
    const open = new MinHeap();
    const distance = new Map([[a.node.key, 0]]);
    const previous = new Map();
    const closed = new Set();
    const heuristic = key => {
      const n = this.nodes.get(key);
      return Math.hypot(n.x - b.node.x, n.z - b.node.z);
    };
    open.push({key: a.node.key, score: heuristic(a.node.key)});

    while (open.size) {
      const current = open.pop();
      if (closed.has(current.key)) continue;
      if (current.key === b.node.key) break;
      closed.add(current.key);
      const base = distance.get(current.key);
      for (const edge of this.edges.get(current.key) || []) {
        if (closed.has(edge.to)) continue;
        const candidate = base + edge.cost;
        if (candidate >= (distance.get(edge.to) ?? Infinity)) continue;
        distance.set(edge.to, candidate);
        previous.set(edge.to, current.key);
        open.push({key: edge.to, score: candidate + heuristic(edge.to)});
      }
    }

    if (!distance.has(b.node.key)) return null;
    const route = [];
    let cursor = b.node.key;
    while (cursor !== undefined) {
      const node = this.nodes.get(cursor);
      route.push({x: node.x, z: node.z});
      if (cursor === a.node.key) break;
      cursor = previous.get(cursor);
    }
    if (route.at(-1)?.x !== a.node.x || route.at(-1)?.z !== a.node.z) return null;
    route.reverse();
    return {
      points: [{x: start.x, z: start.z}, ...route, {x: end.x, z: end.z}],
      distance: distance.get(b.node.key) + a.distance + b.distance,
      networkDistance: distance.get(b.node.key),
      snapStart: a.distance,
      snapEnd: b.distance
    };
  }
}

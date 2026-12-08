import assert from 'node:assert/strict';
import {RoadNavigator} from '../js/road-navigation.js';
const nav=new RoadNavigator({snapMeters:2,maxSnapMeters:20});
const v=(x,z)=>({x,z});
const roads=[{path:[v(0,0),v(20,0),v(40,0)]},{path:[v(20,0),v(20,20),v(40,20),v(40,0)]},{path:[v(100,100),v(120,100)]}];
assert.ok(nav.build(roads)>0);
const route=nav.findRoute(v(1,1),v(39,1));
assert.ok(route,'connected road route should exist');
assert.ok(route.points.length>=3);
assert.ok(route.networkDistance>=40);
assert.equal(nav.findRoute(v(0,0),v(1200,1200)),null,'reject distant unsnapped endpoints');
const disconnected=new RoadNavigator({snapMeters:2,maxSnapMeters:20});disconnected.build([{path:[v(0,0),v(10,0)]},{path:[v(100,100),v(110,100)]}]);
assert.equal(disconnected.findRoute(v(1,0),v(109,100)),null,'do not invent a route across disconnected roads');

const grid = [];
for (let i = 0; i <= 29; i++) {
  const horizontal = [], vertical = [];
  for (let j = 0; j <= 29; j++) {
    horizontal.push(v(j * 10, i * 10));
    vertical.push(v(i * 10, j * 10));
  }
  grid.push({path: horizontal}, {path: vertical});
}
const large = new RoadNavigator({snapMeters: 2, maxSnapMeters: 20});
assert.ok(large.build(grid) >= 900);
const largeRoute = large.findRoute(v(1, 1), v(289, 289));
assert.ok(largeRoute, 'A* should route across a larger connected road grid');
assert.ok(largeRoute.networkDistance >= 570 && largeRoute.networkDistance <= 590);

console.log('Road navigation tests passed');

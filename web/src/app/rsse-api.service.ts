import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface EntityWire {
  'entity/id': string;
  'entity/type': string;
  'entity/name'?: string;
  'entity/energy': number;
  'entity/state': string;
}

export interface EventWire {
  'event/id': string;
  'event/type': string;
  'event/tick': number;
  'event/entities': string[];
  'event/payload': Record<string, unknown>;
}

export interface GraphWire {
  'graph/nodes': string[];
  'graph/edges': Record<string, Record<string, Record<string, string>>>;
}

export interface TimelineEntryWire {
  'timeline/tick': number;
  'timeline/events': EventWire[];
  'timeline/entities': Record<string, EntityWire>;
  'timeline/graph': GraphWire;
}

export interface SimulationWire {
  'simulation/id': string;
  'sim/tick': number;
  'sim/entities': Record<string, EntityWire>;
  'sim/events': EventWire[];
  'sim/timeline': TimelineEntryWire[];
  'sim/graph': GraphWire;
  'sim/seed': number;
}

@Injectable({ providedIn: 'root' })
export class RsseApiService {
  private readonly baseUrl =
    new URLSearchParams(globalThis.location.search).get('api') ?? 'http://localhost:3000';
  private readonly headers = new HttpHeaders({
    accept: 'application/json',
    'content-type': 'application/json'
  });

  constructor(private readonly http: HttpClient) {}

  createSimulation(): Observable<SimulationWire> {
    return this.http.post<SimulationWire>(`${this.baseUrl}/simulations`, this.sampleSimulation(), {
      headers: this.headers
    });
  }

  scheduleEvent(simulationId: string, event: EventWire): Observable<SimulationWire> {
    return this.http.post<SimulationWire>(`${this.baseUrl}/simulations/${simulationId}/events`, event, {
      headers: this.headers
    });
  }

  tick(simulationId: string): Observable<SimulationWire> {
    return this.http.post<SimulationWire>(`${this.baseUrl}/simulations/${simulationId}/tick`, {}, {
      headers: this.headers
    });
  }

  private sampleSimulation(): Record<string, unknown> {
    return {
      entities: [
        {
          'entity/id': 'glucose',
          'entity/type': 'molecule',
          'entity/name': 'glucose',
          'entity/energy': 50,
          'entity/state': 'stable'
        },
        {
          'entity/id': 'atp',
          'entity/type': 'molecule',
          'entity/name': 'atp',
          'entity/energy': 30,
          'entity/state': 'charged'
        },
        {
          'entity/id': 'oxygen',
          'entity/type': 'particle',
          'entity/name': 'oxygen',
          'entity/energy': 18,
          'entity/state': 'diffuse'
        }
      ],
      graph: {
        'graph/nodes': ['glucose', 'atp', 'oxygen'],
        'graph/edges': {
          glucose: {
            atp: { 'edge/type': 'influence' },
            oxygen: { 'edge/type': 'catalyst' }
          },
          atp: {
            oxygen: { 'edge/type': 'transfer' }
          }
        }
      },
      seed: 42
    };
  }
}

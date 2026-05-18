import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild
} from '@angular/core';
import { CommonModule } from '@angular/common';
import * as d3 from 'd3';
import {
  EntityWire,
  EventWire,
  GraphWire,
  RsseApiService,
  SimulationWire
} from './rsse-api.service';

interface GraphNode extends d3.SimulationNodeDatum {
  id: string;
  energy: number;
  state: string;
  type: string;
}

interface GraphLink extends d3.SimulationLinkDatum<GraphNode> {
  source: string | GraphNode;
  target: string | GraphNode;
  type: string;
}

@Component({
  selector: 'rsse-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements AfterViewInit, OnDestroy {
  @ViewChild('graphCanvas', { static: true })
  private readonly graphCanvas!: ElementRef<SVGSVGElement>;

  simulation: SimulationWire | null = null;
  selectedId: string | null = null;
  status = 'API: aguardando primeira simulação';
  busy = false;
  private d3Simulation?: d3.Simulation<GraphNode, GraphLink>;

  constructor(private readonly api: RsseApiService) {}

  ngAfterViewInit(): void {
    this.createSimulation();
  }

  ngOnDestroy(): void {
    this.d3Simulation?.stop();
  }

  get entities(): EntityWire[] {
    return Object.values(this.simulation?.['sim/entities'] ?? {});
  }

  get timeline(): string[] {
    return [...(this.simulation?.['sim/timeline'] ?? [])]
      .reverse()
      .map((entry) => {
        const events = entry['timeline/events'].map((event) => event['event/type']).join(', ');
        return `T=${entry['timeline/tick']} ${events || 'idle'}`;
      });
  }

  get selectedEntity(): EntityWire | null {
    if (!this.selectedId || !this.simulation) {
      return null;
    }

    return this.simulation['sim/entities'][this.selectedId] ?? null;
  }

  createSimulation(): void {
    this.busy = true;
    this.api.createSimulation().subscribe({
      next: (simulation) => {
        this.setSimulation(simulation, 'simulação criada');
        this.scheduleInitialEvents(simulation);
      },
      error: () => this.fail('não foi possível criar simulação')
    });
  }

  tick(): void {
    if (!this.simulation) {
      return;
    }

    this.busy = true;
    this.api.tick(this.simulation['simulation/id']).subscribe({
      next: (simulation) => this.setSimulation(simulation, `tick ${simulation['sim/tick']} aplicado`),
      error: () => this.fail('falha ao avançar tick')
    });
  }

  scheduleMutation(): void {
    if (!this.simulation) {
      return;
    }

    const nextTick = this.simulation['sim/tick'] + 1;
    const event: EventWire = {
      'event/id': `evt-mutation-${Date.now()}`,
      'event/type': 'mutation',
      'event/tick': nextTick,
      'event/entities': ['oxygen'],
      'event/payload': { state: 'reactive' }
    };

    this.busy = true;
    this.api.scheduleEvent(this.simulation['simulation/id'], event).subscribe({
      next: (simulation) => this.setSimulation(simulation, `mutação agendada para T=${nextTick}`),
      error: () => this.fail('falha ao agendar mutação')
    });
  }

  private scheduleInitialEvents(simulation: SimulationWire): void {
    const events: EventWire[] = [
      {
        'event/id': 'evt-bind-1',
        'event/type': 'bind',
        'event/tick': 1,
        'event/entities': ['glucose', 'atp'],
        'event/payload': {}
      },
      {
        'event/id': 'evt-decay-2',
        'event/type': 'decay',
        'event/tick': 2,
        'event/entities': ['atp'],
        'event/payload': { 'energy-loss': 6 }
      },
      {
        'event/id': 'evt-mutation-3',
        'event/type': 'mutation',
        'event/tick': 3,
        'event/entities': ['oxygen'],
        'event/payload': { state: 'reactive' }
      }
    ];

    events.reduce(
      (chain, event) =>
        chain.then(
          () =>
            new Promise<void>((resolve) => {
              this.api.scheduleEvent(simulation['simulation/id'], event).subscribe({
                next: (nextSimulation) => {
                  this.setSimulation(nextSimulation, 'eventos iniciais agendados');
                  resolve();
                },
                error: () => {
                  this.fail('falha ao agendar evento inicial');
                  resolve();
                }
              });
            })
        ),
      Promise.resolve()
    );
  }

  private setSimulation(simulation: SimulationWire, message: string): void {
    this.simulation = simulation;
    this.status = message;
    this.busy = false;
    this.selectedId ??= Object.keys(simulation['sim/entities'])[0] ?? null;
    queueMicrotask(() => this.renderGraph(simulation));
  }

  private fail(message: string): void {
    this.status = message;
    this.busy = false;
  }

  private renderGraph(simulation: SimulationWire): void {
    const svgElement = this.graphCanvas.nativeElement;
    const width = svgElement.clientWidth || 720;
    const height = svgElement.clientHeight || 420;
    const svg = d3.select(svgElement);
    svg.selectAll('*').remove();
    this.d3Simulation?.stop();

    const nodes = this.toGraphNodes(simulation);
    const links = this.toGraphLinks(simulation['sim/graph']);

    const color = d3
      .scaleOrdinal<string>()
      .domain(['stable', 'charged', 'bound', 'reactive', 'diffuse'])
      .range(['#2f7d59', '#936f19', '#255a9b', '#ba3f46', '#5f6472']);

    const link = svg
      .append('g')
      .attr('stroke', '#8b95a5')
      .attr('stroke-width', 1.4)
      .selectAll('line')
      .data(links)
      .join('line');

    const node = svg
      .append('g')
      .selectAll('button')
      .data(nodes)
      .join('circle')
      .attr('r', (datum) => 18 + Math.min(18, datum.energy / 4))
      .attr('fill', (datum) => color(datum.state))
      .attr('stroke', (datum) => (datum.id === this.selectedId ? '#101827' : '#ffffff'))
      .attr('stroke-width', 3)
      .style('cursor', 'pointer')
      .on('click', (_, datum) => {
        this.selectedId = datum.id;
        this.renderGraph(simulation);
      });

    const label = svg
      .append('g')
      .selectAll('text')
      .data(nodes)
      .join('text')
      .text((datum) => datum.id)
      .attr('font-size', 12)
      .attr('font-weight', 700)
      .attr('text-anchor', 'middle')
      .attr('fill', '#18202f')
      .attr('pointer-events', 'none');

    this.d3Simulation = d3
      .forceSimulation(nodes)
      .force('link', d3.forceLink<GraphNode, GraphLink>(links).id((datum) => datum.id).distance(150))
      .force('charge', d3.forceManyBody().strength(-320))
      .force('center', d3.forceCenter(width / 2, height / 2))
      .force('collision', d3.forceCollide<GraphNode>().radius((datum) => 34 + datum.energy / 5))
      .on('tick', () => {
        link
          .attr('x1', (datum) => this.x(datum.source))
          .attr('y1', (datum) => this.y(datum.source))
          .attr('x2', (datum) => this.x(datum.target))
          .attr('y2', (datum) => this.y(datum.target));

        node.attr('cx', (datum) => datum.x ?? 0).attr('cy', (datum) => datum.y ?? 0);
        label.attr('x', (datum) => datum.x ?? 0).attr('y', (datum) => (datum.y ?? 0) + 4);
      });
  }

  private toGraphNodes(simulation: SimulationWire): GraphNode[] {
    return Object.values(simulation['sim/entities']).map((entity) => ({
      id: entity['entity/id'],
      energy: entity['entity/energy'],
      state: entity['entity/state'],
      type: entity['entity/type']
    }));
  }

  private toGraphLinks(graph: GraphWire): GraphLink[] {
    return Object.entries(graph['graph/edges'] ?? {}).flatMap(([source, targets]) =>
      Object.entries(targets).map(([target, attrs]) => ({
        source,
        target,
        type: attrs['edge/type'] ?? 'influence'
      }))
    );
  }

  private x(node: string | GraphNode): number {
    return typeof node === 'string' ? 0 : node.x ?? 0;
  }

  private y(node: string | GraphNode): number {
    return typeof node === 'string' ? 0 : node.y ?? 0;
  }
}

import { Service } from '@angular/core';
import { httpResource } from '@angular/common/http';

export interface Instance {
  name: string;
}

@Service()
export class InstanceService {
  readonly instance = httpResource<Instance>(() => '/api/instance');
}

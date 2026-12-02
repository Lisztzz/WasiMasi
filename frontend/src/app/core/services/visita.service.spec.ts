import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { VisitaService } from './visita.service';

/** Validación TB4 - Solicitudes de visita vistas por el buscador. */
describe('VisitaService', () => {
  let service: VisitaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(VisitaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('pide las solicitudes del buscador autenticado', () => {
    service.misSolicitudes().subscribe((lista) => expect(lista).toEqual([]));

    const req = httpMock.expectOne(`${environment.apiUrl}/visitas/mis-solicitudes`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});

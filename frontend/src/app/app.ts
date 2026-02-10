import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrls: ['./app.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class App implements OnInit {
  clientes: any[] = [];
  planes: any[] = [];
  polizas: any[] = [];

  nuevoCliente = { nombres: '', identificacion: '', email: '', telefono: '' };
  nuevoPlan = { nombre: '', tipo: 'VIDA', primaBase: 0, coberturaMax: 0 };
  nuevaPoliza = {
    numeroPoliza: '',
    fechaInicio: '',
    fechaFin: '',
    primaMensual: 0,
    estado: 'ACTIVA',
    clienteId: null as number | null,
    planId: null as number | null
  };

  // Variables para modo edición
  editandoCliente = false;
  clienteEnEdicion: any = null;
  editandoPlan = false;
  planEnEdicion: any = null;
  editandoPoliza = false;
  polizaEnEdicion: any = null;

  tabActivo = 'clientes';
  mensajeError = '';
  mensajeExito = '';
  cargando = false;

  // Fecha actual para bloquear fechas pasadas en los inputs de tipo date
  fechaActual = new Date().toISOString().split('T')[0];

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    console.log('Aplicación iniciada - Probando conexiones...');
    this.probarConexiones();
    this.cargarDatos();
  }

  cargarDatos(): void {
    console.log('Cargando datos de todos los servicios...');
    this.cargando = true;
    let completadas = 0;
    const total = 3;
    const onComplete = () => {
      completadas++;
      if (completadas === total) {
        this.cargando = false;
        console.log('Carga completa');
      }
    };

    this.http.get<any[]>('/api/clientes').subscribe({
      next: (data) => {
        console.log('Clientes cargados:', data.length);
        this.clientes = data;
        onComplete();
      },
      error: (err) => {
        console.error('Error cargando clientes:', err);
        this.mensajeError = `Error cargando clientes: ${err.status}`;
        onComplete();
      }
    });

    this.http.get<any[]>('/api/planes').subscribe({
      next: (data) => {
        console.log('Planes cargados:', data.length);
        this.planes = data;
        onComplete();
      },
      error: (err) => {
        console.error('Error cargando planes:', err);
        onComplete();
      }
    });

    this.http.get<any[]>('/api/polizas').subscribe({
      next: (data) => {
        console.log('Pólizas cargadas:', data.length);
        this.polizas = data;
        onComplete();
      },
      error: (err) => {
        console.error('Error cargando pólizas:', err);
        onComplete();
      }
    });
  }

  // ========== CLIENTES ==========
  cargarClientes(): void {
    this.http.get<any[]>('/api/clientes').subscribe({
      next: (data) => {
        console.log('Clientes cargados:', data.length);
        this.clientes = data;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error cargando clientes:', err);
        this.mensajeError = `Error cargando clientes: ${err.status} ${err.statusText}`;
      }
    });
  }

  editarCliente(cliente: any) {
    this.editandoCliente = true;
    this.clienteEnEdicion = { ...cliente };
    this.nuevoCliente = { ...cliente };
    this.cambiarTab('clientes');
  }

  agregarCliente(): void {
    if (!this.nuevoCliente.nombres || !this.nuevoCliente.identificacion) {
      this.mensajeError = 'Nombre e identificación son obligatorios';
      return;
    }
    if (!this.nuevoCliente.email) {
      this.mensajeError = 'Email es obligatorio';
      return;
    }
    if (!this.nuevoCliente.telefono) {
      this.mensajeError = 'Teléfono es obligatorio';
      return;
    }

    this.cargando = true;

    if (this.editandoCliente && this.clienteEnEdicion) {
      this.http.put(`/api/clientes/${this.clienteEnEdicion.id}`, this.nuevoCliente).subscribe({
        next: (response) => {
          console.log('Cliente actualizado:', response);
          this.mensajeExito = 'Cliente actualizado exitosamente';
          this.mensajeError = '';
          this.editandoCliente = false;
          this.clienteEnEdicion = null;
          this.cargarClientes();
          this.nuevoCliente = { nombres: '', identificacion: '', email: '', telefono: '' };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error actualizando cliente:', err);
          this.mensajeError = `Error: ${err.error?.message || err.statusText || 'Error desconocido'}`;
          this.cargando = false;
        }
      });
    } else {
      this.http.post('/api/clientes', this.nuevoCliente).subscribe({
        next: (response) => {
          console.log('Cliente agregado:', response);
          this.mensajeExito = 'Cliente agregado exitosamente';
          this.mensajeError = '';
          this.cargarClientes();
          this.nuevoCliente = { nombres: '', identificacion: '', email: '', telefono: '' };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error agregando cliente:', err);
          this.mensajeError = `Error: ${err.error?.message || err.statusText || 'Error desconocido'}`;
          this.cargando = false;
        }
      });
    }
  }

  eliminarCliente(id: number): void {
    if (!confirm('¿Está seguro de eliminar este cliente?')) return;
    this.http.delete(`/api/clientes/${id}`).subscribe({
      next: () => {
        console.log('Cliente eliminado:', id);
        this.mensajeExito = 'Cliente eliminado exitosamente';
        this.cargarClientes();
        setTimeout(() => { this.mensajeExito = ''; }, 3000);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error eliminando cliente:', err);
        this.mensajeError = 'Error eliminando cliente';
      }
    });
  }

  // ========== PLANES ==========
  cargarPlanes(): void {
    this.http.get<any[]>('/api/planes').subscribe({
      next: (data) => {
        console.log('Planes cargados:', data.length);
        this.planes = data;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error cargando planes:', err);
        this.mensajeError = `Error cargando planes: ${err.status} ${err.statusText}`;
      }
    });
  }

  editarPlan(plan: any) {
    this.editandoPlan = true;
    this.planEnEdicion = { ...plan };
    this.nuevoPlan = { ...plan };
    this.cambiarTab('planes');
  }

  agregarPlan(): void {
    if (!this.nuevoPlan.nombre) {
      this.mensajeError = 'El nombre del plan es obligatorio';
      return;
    }
    if (this.nuevoPlan.primaBase <= 0) {
      this.mensajeError = 'La prima base debe ser mayor a 0';
      return;
    }
    if (this.nuevoPlan.coberturaMax <= 0) {
      this.mensajeError = 'La cobertura máxima debe ser mayor a 0';
      return;
    }

    this.cargando = true;

    if (this.editandoPlan && this.planEnEdicion) {
      this.http.put(`/api/planes/${this.planEnEdicion.id}`, this.nuevoPlan).subscribe({
        next: (response) => {
          console.log('Plan actualizado:', response);
          this.mensajeExito = 'Plan actualizado exitosamente';
          this.mensajeError = '';
          this.editandoPlan = false;
          this.planEnEdicion = null;
          this.cargarPlanes();
          this.nuevoPlan = { nombre: '', tipo: 'VIDA', primaBase: 0, coberturaMax: 0 };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error actualizando plan:', err);
          this.mensajeError = `Error: ${err.error?.message || err.statusText || 'Error desconocido'}`;
          this.cargando = false;
        }
      });
    } else {
      this.http.post('/api/planes', this.nuevoPlan).subscribe({
        next: (response) => {
          console.log('Plan agregado:', response);
          this.mensajeExito = 'Plan agregado exitosamente';
          this.mensajeError = '';
          this.cargarPlanes();
          this.nuevoPlan = { nombre: '', tipo: 'VIDA', primaBase: 0, coberturaMax: 0 };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error agregando plan:', err);
          this.mensajeError = `Error: ${err.error?.message || err.statusText || 'Error desconocido'}`;
          this.cargando = false;
        }
      });
    }
  }

  eliminarPlan(id: number): void {
    if (!confirm('¿Está seguro de eliminar este plan?')) return;
    this.http.delete(`/api/planes/${id}`).subscribe({
      next: () => {
        console.log('Plan eliminado:', id);
        this.mensajeExito = 'Plan eliminado exitosamente';
        this.cargarPlanes();
        setTimeout(() => { this.mensajeExito = ''; }, 3000);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error eliminando plan:', err);
        this.mensajeError = 'Error eliminando plan';
      }
    });
  }

  // ========== PÓLIZAS ==========
  cargarPolizas(): void {
    this.http.get<any[]>('/api/polizas').subscribe({
      next: (data) => {
        console.log('Pólizas cargadas:', data.length);
        this.polizas = data;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error cargando pólizas:', err);
        this.mensajeError = `Error cargando pólizas: ${err.status} ${err.statusText}`;
      }
    });
  }

  editarPoliza(poliza: any) {
    this.editandoPoliza = true;
    this.polizaEnEdicion = { ...poliza };
    this.nuevaPoliza = {
      numeroPoliza: poliza.numeroPoliza,
      fechaInicio: poliza.fechaInicio,
      fechaFin: poliza.fechaFin,
      primaMensual: poliza.primaMensual,
      estado: poliza.estado,
      clienteId: poliza.clienteId,
      planId: poliza.planId
    };
    this.cambiarTab('polizas');
  }

  agregarPoliza(): void {
    if (!this.nuevaPoliza.numeroPoliza) {
      this.mensajeError = 'El número de póliza es obligatorio';
      return;
    }
    if (!this.nuevaPoliza.fechaInicio) {
      this.mensajeError = 'La fecha de inicio es obligatoria';
      return;
    }
    if (!this.nuevaPoliza.fechaFin) {
      this.mensajeError = 'La fecha de fin es obligatoria';
      return;
    }
    if (!this.nuevaPoliza.clienteId) {
      this.mensajeError = 'Debe seleccionar un cliente';
      return;
    }
    if (!this.nuevaPoliza.planId) {
      this.mensajeError = 'Debe seleccionar un plan';
      return;
    }
    if (this.nuevaPoliza.primaMensual <= 0) {
      this.mensajeError = 'La prima mensual debe ser mayor a 0';
      return;
    }

    const inicio = new Date(this.nuevaPoliza.fechaInicio);
    const fin = new Date(this.nuevaPoliza.fechaFin);

    if (fin <= inicio) {
      this.mensajeError = 'La fecha de fin debe ser posterior a la fecha de inicio';
      return;
    }

    if (inicio < new Date()) {
      this.mensajeError = 'La fecha de inicio debe ser hoy o en el futuro';
      return;
    }

    const poliza = {
      ...this.nuevaPoliza,
      clienteId: Number(this.nuevaPoliza.clienteId),
      planId: Number(this.nuevaPoliza.planId),
      fechaInicio: this.nuevaPoliza.fechaInicio,
      fechaFin: this.nuevaPoliza.fechaFin
    };

    console.log('Enviando póliza:', poliza);

    this.cargando = true;

    if (this.editandoPoliza && this.polizaEnEdicion) {
      this.http.put(`/api/polizas/${this.polizaEnEdicion.id}`, poliza).subscribe({
        next: (response) => {
          console.log('Póliza actualizada:', response);
          this.mensajeExito = 'Póliza actualizada exitosamente';
          this.mensajeError = '';
          this.editandoPoliza = false;
          this.polizaEnEdicion = null;
          this.cargarPolizas();
          this.nuevaPoliza = {
            numeroPoliza: '',
            fechaInicio: '',
            fechaFin: '',
            primaMensual: 0,
            estado: 'ACTIVA',
            clienteId: null,
            planId: null
          };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error actualizando póliza:', err);
          if (err.status === 400) {
            const msg = err.error?.message ||
              err.error?.errors?.fechaFin ||
              err.error?.errors?.fechaInicio ||
              err.error?.errors?.numeroPoliza ||
              'Error de validación en los datos';
            this.mensajeError = msg;
          } else {
            this.mensajeError = `Error ${err.status}: ${err.statusText || 'desconocido'}`;
          }
          this.cargando = false;
        }
      });
    } else {
      this.http.post('/api/polizas', poliza).subscribe({
        next: (response) => {
          console.log('Póliza agregada:', response);
          this.mensajeExito = 'Póliza emitida exitosamente';
          this.mensajeError = '';
          this.cargarPolizas();
          this.nuevaPoliza = {
            numeroPoliza: '',
            fechaInicio: '',
            fechaFin: '',
            primaMensual: 0,
            estado: 'ACTIVA',
            clienteId: null,
            planId: null
          };
          this.cargando = false;
          setTimeout(() => { this.mensajeExito = ''; }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error agregando póliza:', err);
          if (err.status === 400) {
            const msg = err.error?.message ||
              err.error?.errors?.fechaFin ||
              err.error?.errors?.fechaInicio ||
              err.error?.errors?.numeroPoliza ||
              'Error de validación en los datos';
            this.mensajeError = msg;
          } else {
            this.mensajeError = `Error ${err.status}: ${err.statusText || 'desconocido'}`;
          }
          this.cargando = false;
        }
      });
    }
  }

  eliminarPoliza(id: number): void {
    if (!confirm('¿Está seguro de eliminar esta póliza?')) return;
    this.http.delete(`/api/polizas/${id}`).subscribe({
      next: () => {
        console.log('Póliza eliminada:', id);
        this.mensajeExito = 'Póliza eliminada exitosamente';
        this.cargarPolizas();
        setTimeout(() => { this.mensajeExito = ''; }, 3000);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error eliminando póliza:', err);
        this.mensajeError = 'Error eliminando póliza';
      }
    });
  }

  // ========== UTILIDADES ==========
  cambiarTab(tab: string): void {
    this.tabActivo = tab;
    this.mensajeError = '';
    this.mensajeExito = '';
    if (tab === 'clientes') {
      this.cargarClientes();
    } else if (tab === 'planes') {
      this.cargarPlanes();
    } else if (tab === 'polizas') {
      this.cargarPolizas();
    }
  }

  obtenerNombreCliente(id: number): string {
    const cliente = this.clientes.find(c => c.id === id);
    return cliente ? cliente.nombres : `Cliente ${id}`;
  }

  obtenerNombrePlan(id: number): string {
    const plan = this.planes.find(p => p.id === id);
    return plan ? `${plan.nombre} (${plan.tipo})` : `Plan ${id}`;
  }

  // ========== DIAGNÓSTICO ==========
  probarConexiones(): void {
    console.log('=== PRUEBA DE CONEXIONES ===');
    const servicios = [
      { nombre: 'Clientes', url: '/api/clientes' },
      { nombre: 'Planes', url: '/api/planes' },
      { nombre: 'Pólizas', url: '/api/polizas' }
    ];

    servicios.forEach(servicio => {
      this.http.get(servicio.url, { observe: 'response' }).subscribe({
        next: (resp) => {
          console.log(`✓ ${servicio.nombre}: ${resp.status} ${resp.statusText}`);
        },
        error: (err) => {
          console.error(`✗ ${servicio.nombre}: ${err.status} ${err.statusText}`);
        }
      });
    });
  }

  formatearFecha(fechaString: string): string {
    if (!fechaString) return '';
    const fecha = new Date(fechaString);
    return fecha.toLocaleDateString('es-ES');
  }

  limpiarError(): void {
    this.mensajeError = '';
  }

  recargarTodo(): void {
    this.mensajeError = '';
    this.mensajeExito = 'Recargando datos...';
    this.cargarDatos();
    setTimeout(() => {
      this.mensajeExito = '';
    }, 2000);
  }
}

import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { SessaoService } from '../../services/sessao-service';

@Component({
  selector: 'app-entrar',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatInputModule],
  templateUrl: './entrar.html',
  styleUrl: './entrar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Entrar {
  private readonly sessao = inject(SessaoService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(NonNullableFormBuilder);

  protected readonly enviando = signal(false);
  protected readonly pausado = signal(false);
  protected readonly trocas = [
    ['photo_camera', 'backpack'],
    ['menu_book', 'headphones'],
    ['directions_bike', 'sports_basketball'],
  ];
  protected readonly erro = signal('');
  protected readonly form = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', Validators.required],
  });

  protected entrar(): void {
    if (this.form.invalid || this.enviando()) {
      return;
    }

    const { email, senha } = this.form.getRawValue();
    this.enviando.set(true);
    this.erro.set('');
    this.sessao
      .entrar(email.trim(), senha)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.enviando.set(false)),
      )
      .subscribe({
        next: () => void this.router.navigate(['/usuarios']),
        error: (erro: unknown) => {
          const credenciaisInvalidas = erro instanceof HttpErrorResponse && erro.status === 401;
          this.erro.set(
            credenciaisInvalidas
              ? 'E-mail ou senha incorretos.'
              : 'Não foi possível entrar. Tente novamente.',
          );
        },
      });
  }
}

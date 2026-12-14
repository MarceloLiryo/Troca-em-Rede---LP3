import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Router, RouterLink } from '@angular/router';
import { filter, finalize, switchMap, tap } from 'rxjs';

import {
  DadosReputacaoDialog,
  ReputacaoDialog,
} from '../../../avaliacoes/components/reputacao-dialog/reputacao-dialog';
import { Confirmacao, DadosConfirmacao } from '../../../shared/components/confirmacao/confirmacao';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { SessaoService } from '../../../sessao/services/sessao-service';
import { UsuariosLista } from '../../components/usuarios-lista/usuarios-lista';
import { UsuarioResumo } from '../../models/usuario';
import { UsuarioService } from '../../services/usuario-service';

@Component({
  selector: 'app-usuarios',
  imports: [
    RouterLink,
    MatButtonModule,
    MatDialogModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    UsuariosLista,
  ],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Usuarios {
  private readonly service = inject(UsuarioService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly router = inject(Router);
  protected readonly sessao = inject(SessaoService);

  protected readonly usuarios = signal<UsuarioResumo[]>([]);
  protected readonly carregando = signal(false);
  protected readonly excluindo = signal(false);
  protected readonly erroLista = signal('');
  protected readonly erroExclusao = signal('');

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erroLista.set('');
    this.service
      .listar()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (usuarios) => this.usuarios.set(usuarios),
        error: (erro: unknown) =>
          this.erroLista.set(mensagemErroDaApi(erro, 'Não foi possível carregar os usuários.')),
      });
  }

  protected verAvaliacoes(usuario: UsuarioResumo): void {
    this.dialog.open<ReputacaoDialog, DadosReputacaoDialog>(ReputacaoDialog, {
      data: { usuarioId: usuario.id, usuarioNome: usuario.nome },
      width: '28rem',
    });
  }

  protected confirmarExclusao(usuario: UsuarioResumo): void {
    this.erroExclusao.set('');
    this.dialog
      .open<Confirmacao, DadosConfirmacao, boolean>(Confirmacao, {
        data: {
          titulo: 'Excluir usuário?',
          mensagem: `Você deseja excluir ${usuario.nome}?`,
          acao: 'Excluir usuário',
        },
        width: '26rem',
        autoFocus: 'first-tabbable',
      })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        tap(() => this.excluindo.set(true)),
        switchMap(() => this.service.excluir(usuario.id)),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.excluindo.set(false)),
      )
      .subscribe({
        next: () => {
          this.snackBar.open('Usuário excluído.', 'Fechar', { duration: 4000 });
          this.sessao.esquecerConta();
          void this.router.navigate(['/entrar']);
        },
        error: (erro: unknown) =>
          this.erroExclusao.set(mensagemErroDaApi(erro, 'Não foi possível excluir o usuário.')),
      });
  }
}

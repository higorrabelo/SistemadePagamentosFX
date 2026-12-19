package com.Controllers;

import com.Models.Conta;
import com.Models.Usuario;
import com.Repositories.ContaRepository;
import com.Repositories.UsuarioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PrimaryController {

    @FXML private TabPane mainTabPane;
    @FXML private Label lblUsuarioAtivo;
    @FXML private Label lblStatus;

    // Aba Usuário
    @FXML private TextField txtNomeUsuario;
    @FXML private TextField txtEmailUsuario;
    @FXML private PasswordField txtSenhaUsuario;
    @FXML private PasswordField txtConfirmarSenhaUsuario;
    @FXML private DatePicker dpNascimentoUsuario;
    @FXML private TextField txtEnderecoUsuario;
    @FXML private TextField txtRendaMensal;
    @FXML private TextField txtCarteira;

    // Aba Contas
    @FXML private ComboBox<Usuario> cmbUsuarioConta;
    @FXML private TextField txtNomeConta;
    @FXML private TextField txtValorConta;
    @FXML private DatePicker dpVencimentoConta;
    @FXML private ComboBox<Conta.Situacao> cmbSituacaoConta;
    @FXML private TextField txtCategoriaConta;
    @FXML private TextArea txtObservacoesConta;

    @FXML private TableView<Conta> tblContas;
    @FXML private TableColumn<Conta, String> colNomeConta;
    @FXML private TableColumn<Conta, String> colValorConta;
    @FXML private TableColumn<Conta, String> colVencimentoConta;
    @FXML private TableColumn<Conta, String> colSituacaoConta;
    @FXML private TableColumn<Conta, String> colCategoriaConta;

    // Aba Edição (índice 2)
    @FXML private VBox boxLoginEdicao;
    @FXML private VBox boxConteudoEdicao;
    @FXML private TextField txtLoginEmail;
    @FXML private PasswordField txtLoginSenha;
    @FXML private Label lblStatusEdicao;

    @FXML private TextField txtEditNomeUsuario;
    @FXML private TextField txtEditEmailUsuario;
    @FXML private TextField txtEditRendaMensal;
    @FXML private TextField txtEditCarteira;
    @FXML private TextField txtEditEnderecoUsuario;

    @FXML private TableView<Conta> tblEditContas;
    @FXML private TableColumn<Conta, String> colEditNomeConta;
    @FXML private TableColumn<Conta, String> colEditValorConta;
    @FXML private TableColumn<Conta, String> colEditVencimentoConta;
    @FXML private TableColumn<Conta, String> colEditSituacaoConta;
    @FXML private TextField txtEditNomeConta;
    @FXML private TextField txtEditValorConta;
    @FXML private DatePicker dpEditVencimentoConta;
    @FXML private ComboBox<Conta.Situacao> cmbEditSituacaoConta;
    @FXML private TextField txtEditCategoriaConta;
    @FXML private DatePicker dpImpressaoInicio;
    @FXML private DatePicker dpImpressaoFim;

    private Usuario usuarioAutenticado;
    private Conta contaEmEdicao;
    private final ObservableList<Conta> contasEdicao = FXCollections.observableArrayList();

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();
    private final ContaRepository contaRepository = new ContaRepository();

    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private final ObservableList<Conta> contas = FXCollections.observableArrayList();

    private boolean carregandoUsuarios = false;

    @FXML
    public void initialize() {
        cmbSituacaoConta.setItems(FXCollections.observableArrayList(Conta.Situacao.values()));
        cmbSituacaoConta.setValue(Conta.Situacao.NAO_PAGO);

        cmbUsuarioConta.setItems(usuarios);
        configurarComboUsuario();

        tblContas.setItems(contas);
        configurarColunasContas();

        cmbUsuarioConta.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, novoUsuario) -> {
            atualizarCabecalhoUsuario(novoUsuario);
            recarregarTabelaContas(novoUsuario);
        });

        cmbEditSituacaoConta.setItems(FXCollections.observableArrayList(Conta.Situacao.values()));
        tblEditContas.setItems(contasEdicao);
        configurarColunasEdicaoContas();
        bloquearEdicao();

        tblEditContas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, conta) -> {
            contaEmEdicao = conta;
            preencherFormularioConta(conta);
        });

        if (mainTabPane != null) {
            mainTabPane.getSelectionModel().selectedIndexProperty().addListener((obs, oldIdx, newIdx) -> {
                if (oldIdx != null && oldIdx.intValue() == 2 && newIdx != null && newIdx.intValue() != 2) {
                    onSairEdicao();
                }
                if (!carregandoUsuarios && newIdx != null && newIdx.intValue() == 1) {
                    carregarUsuarios();
                }
            });
        }

        carregarUsuarios();
    }

    @FXML
    private void onEntrarEdicao() {
        String email = txtLoginEmail.getText() != null ? txtLoginEmail.getText().trim() : "";
        String senha = txtLoginSenha.getText() != null ? txtLoginSenha.getText() : "";

        if (email.isEmpty() || senha.isEmpty()) {
            lblStatusEdicao.setText("Informe e-mail e senha para acessar a edição.");
            return;
        }

        Usuario autenticado = usuarioRepository.autenticar(email, senha);
        if (autenticado == null) {
            lblStatusEdicao.setText("E-mail ou senha inválidos.");
            txtLoginSenha.clear();
            return;
        }

        usuarioAutenticado = autenticado;
        txtLoginSenha.clear();
        lblStatusEdicao.setText("Autenticado como " + autenticado.getNome() + ".");

        boxLoginEdicao.setVisible(false);
        boxLoginEdicao.setManaged(false);
        boxConteudoEdicao.setVisible(true);
        boxConteudoEdicao.setManaged(true);

        preencherFormularioUsuario(autenticado);
        recarregarContasEdicao();
    }

    @FXML
    private void onSairEdicao() {
        usuarioAutenticado = null;
        contaEmEdicao = null;
        bloquearEdicao();
    }

    private void bloquearEdicao() {
        if (boxConteudoEdicao != null) {
            boxConteudoEdicao.setVisible(false);
            boxConteudoEdicao.setManaged(false);
        }
        if (boxLoginEdicao != null) {
            boxLoginEdicao.setVisible(true);
            boxLoginEdicao.setManaged(true);
        }
        contasEdicao.clear();
        preencherFormularioConta(null);
    }

    @FXML
    private void onSalvarEdicaoUsuario() {
        if (usuarioAutenticado == null) {
            lblStatusEdicao.setText("Faça login antes de editar o usuário.");
            return;
        }

        usuarioAutenticado.setNome(txtEditNomeUsuario.getText().trim());
        usuarioAutenticado.setEmail(txtEditEmailUsuario.getText().trim());
        usuarioAutenticado.setRendaMensal(parseMoeda(txtEditRendaMensal.getText()));
        usuarioAutenticado.setCarteira(parseMoeda(txtEditCarteira.getText()));
        usuarioAutenticado.setEndereco(txtEditEnderecoUsuario.getText().trim());

        Usuario atualizado = usuarioRepository.salvar(usuarioAutenticado);
        usuarioAutenticado = atualizado;

        carregarUsuarios(atualizado.getId());
        lblStatusEdicao.setText("Dados do usuário atualizados.");
    }

    @FXML
    private void onSalvarEdicaoConta() {
        if (usuarioAutenticado == null || contaEmEdicao == null) {
            lblStatusEdicao.setText("Selecione uma conta para editar.");
            return;
        }

        Long idConta = contaEmEdicao.getId();
        Conta.Situacao situacaoOriginal = contaEmEdicao.getSituacao();

        Conta copiaEdicao = new Conta();
        copiaEdicao.setId(idConta);
        copiaEdicao.setUsuario(contaEmEdicao.getUsuario());
        copiaEdicao.setNome(txtEditNomeConta.getText().trim());
        copiaEdicao.setValor(parseMoeda(txtEditValorConta.getText()));
        copiaEdicao.setVencimento(dpEditVencimentoConta.getValue());
        copiaEdicao.setSituacao(cmbEditSituacaoConta.getValue());
        copiaEdicao.setCategoria(txtEditCategoriaConta.getText().trim());
        copiaEdicao.setObservacoes(contaEmEdicao.getObservacoes());

        try {
            contaRepository.salvarEdicaoComCarteira(copiaEdicao);
        } catch (IllegalStateException e) {
            cmbEditSituacaoConta.setValue(situacaoOriginal);
            lblStatusEdicao.setText(e.getMessage());
            return;
        } catch (Exception e) {
            cmbEditSituacaoConta.setValue(situacaoOriginal);
            lblStatusEdicao.setText("Erro ao salvar conta/carteira: " + e.getMessage());
            return;
        }

        recarregarContasEdicao();

        final Long idUsuarioAuth = usuarioAutenticado.getId();
        usuarioRepository.listarTodos().stream()
                .filter(u -> idUsuarioAuth.equals(u.getId()))
                .findFirst()
                .ifPresent(u -> {
                    usuarioAutenticado = u;
                    preencherFormularioUsuario(u);
                });

        carregarUsuarios(idUsuarioAuth);

        Usuario selecionado = cmbUsuarioConta.getValue();
        if (selecionado != null && idUsuarioAuth.equals(selecionado.getId())) {
            recarregarTabelaContas(selecionado);
        }

        tblEditContas.getItems().stream()
                .filter(c -> idConta != null && idConta.equals(c.getId()))
                .findFirst()
                .ifPresent(c -> {
                    contaEmEdicao = c;
                    tblEditContas.getSelectionModel().select(c);
                    preencherFormularioConta(c);
                });

        lblStatusEdicao.setText("Conta e carteira atualizadas com sucesso.");
    }

    private void recarregarContasEdicao() {
        contasEdicao.clear();
        if (usuarioAutenticado != null && usuarioAutenticado.getId() != null) {
            List<Conta> lista = new ArrayList<>(contaRepository.listarPorUsuario(usuarioAutenticado.getId()));
            Collections.sort(lista);
            contasEdicao.addAll(lista);
        }
    }

    private void configurarComboUsuario() {
        cmbUsuarioConta.setButtonCell(criarCelulaUsuario());
        cmbUsuarioConta.setCellFactory(lv -> criarCelulaUsuario());
    }

    private ListCell<Usuario> criarCelulaUsuario() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Usuario item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNome() + " (" + item.getEmail() + ")");
            }
        };
    }

    private void configurarColunasContas() {
        colNomeConta.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNome()));
        colValorConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getValor() != null ? "R$ " + data.getValue().getValor().toPlainString() : "R$ 0.00"
        ));
        colVencimentoConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getVencimento() != null ? data.getValue().getVencimento().toString() : ""
        ));
        colSituacaoConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getSituacao() != null ? data.getValue().getSituacao().name() : ""
        ));
        colCategoriaConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCategoria() != null ? data.getValue().getCategoria() : ""
        ));
    }

    @FXML
    private void onSalvarUsuario() {
        String nome = txtNomeUsuario.getText().trim();
        String email = txtEmailUsuario.getText().trim();
        String senha = txtSenhaUsuario.getText();
        String confirmarSenha = txtConfirmarSenhaUsuario.getText();

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
            lblStatus.setText("Preencha nome, e-mail, senha e confirmação de senha.");
            return;
        }

        if (!senha.equals(confirmarSenha)) {
            lblStatus.setText("As senhas não conferem.");
            txtConfirmarSenhaUsuario.requestFocus();
            return;
        }

        BigDecimal renda = parseMoeda(txtRendaMensal.getText());
        BigDecimal carteira = parseMoeda(txtCarteira.getText());
        LocalDate nascimento = dpNascimentoUsuario.getValue();
        String endereco = txtEnderecoUsuario.getText().trim();

        Usuario usuario = new Usuario(null, nome, email, senha, nascimento, endereco, renda, carteira);
        Usuario salvo;

        try {
            salvo = usuarioRepository.salvar(usuario);
        } catch (Exception e) {
            if (isEmailDuplicado(e) || temCausaDuplicada(e)) {
                lblStatus.setText("Já existe um usuário cadastrado com o e-mail " + email + ".");
                txtEmailUsuario.requestFocus();
            } else {
                lblStatus.setText("Erro ao salvar usuário: " + e.getMessage());
            }
            return;
        }

        carregarUsuarios(salvo.getId());
        Usuario selecionado = cmbUsuarioConta.getValue();
        atualizarCabecalhoUsuario(selecionado != null ? selecionado : salvo);
        recarregarTabelaContas(selecionado);

        onLimparUsuario();
        lblStatus.setText("Usuário salvo com sucesso: " + salvo.getNome());
    }

    private boolean temCausaDuplicada(Throwable throwable) {
        Throwable atual = throwable;
        while (atual != null) {
            String msg = atual.getMessage();
            if (msg != null && (msg.contains("23505") || msg.contains("ukkfsp0s1tflm1cwlj8idhqsad0"))) {
                return true;
            }
            atual = atual.getCause();
        }
        return false;
    }

    private void configurarColunasEdicaoContas() {
        colEditNomeConta.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNome()));
        colEditValorConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getValor() != null ? "R$ " + data.getValue().getValor().toPlainString() : "R$ 0.00"
        ));
        colEditVencimentoConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getVencimento() != null ? data.getValue().getVencimento().toString() : ""
        ));
        colEditSituacaoConta.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getSituacao() != null ? data.getValue().getSituacao().name() : ""
        ));
    }

    private void preencherFormularioUsuario(Usuario usuario) {
        if (usuario == null) {
            txtEditNomeUsuario.clear();
            txtEditEmailUsuario.clear();
            txtEditRendaMensal.clear();
            txtEditCarteira.clear();
            txtEditEnderecoUsuario.clear();
            return;
        }
        txtEditNomeUsuario.setText(usuario.getNome() != null ? usuario.getNome() : "");
        txtEditEmailUsuario.setText(usuario.getEmail() != null ? usuario.getEmail() : "");
        txtEditRendaMensal.setText(usuario.getRendaMensal() != null ? usuario.getRendaMensal().toPlainString() : "");
        txtEditCarteira.setText(usuario.getCarteira() != null ? usuario.getCarteira().toPlainString() : "");
        txtEditEnderecoUsuario.setText(usuario.getEndereco() != null ? usuario.getEndereco() : "");
    }

    private void preencherFormularioConta(Conta conta) {
        if (conta == null) {
            txtEditNomeConta.clear();
            txtEditValorConta.clear();
            dpEditVencimentoConta.setValue(null);
            cmbEditSituacaoConta.setValue(Conta.Situacao.NAO_PAGO);
            txtEditCategoriaConta.clear();
            return;
        }
        txtEditNomeConta.setText(conta.getNome() != null ? conta.getNome() : "");
        txtEditValorConta.setText(conta.getValor() != null ? conta.getValor().toPlainString() : "");
        dpEditVencimentoConta.setValue(conta.getVencimento());
        cmbEditSituacaoConta.setValue(conta.getSituacao() != null ? conta.getSituacao() : Conta.Situacao.NAO_PAGO);
        txtEditCategoriaConta.setText(conta.getCategoria() != null ? conta.getCategoria() : "");
    }

    private boolean isEmailDuplicado(Throwable error) {
        Throwable atual = error;
        while (atual != null) {
            if (atual instanceof java.sql.SQLException sqlEx && "23505".equals(sqlEx.getSQLState())) {
                String msg = sqlEx.getMessage();
                return msg == null || msg.contains("ukkfsp0s1tflm1cwlj8idhqsad0") || msg.contains("email");
            }
            atual = atual.getCause();
        }
        return false;
    }

    @FXML
    private void onLimparUsuario() {
        txtNomeUsuario.clear();
        txtEmailUsuario.clear();
        txtSenhaUsuario.clear();
        txtConfirmarSenhaUsuario.clear();
        dpNascimentoUsuario.setValue(null);
        txtEnderecoUsuario.clear();
        txtRendaMensal.clear();
        txtCarteira.clear();
        lblStatus.setText("Campos de usuário limpos.");
    }

    @FXML
    private void onIrParaContas() {
        carregarUsuarios();
        mainTabPane.getSelectionModel().select(1);
    }

    @FXML
    private void onSalvarConta() {
        Usuario usuario = cmbUsuarioConta.getValue();
        String nomeConta = txtNomeConta.getText().trim();
        LocalDate vencimento = dpVencimentoConta.getValue();

        if (usuario == null || usuario.getId() == null) {
            lblStatus.setText("Selecione ou cadastre um usuário antes de salvar a conta.");
            return;
        }
        if (nomeConta.isEmpty() || vencimento == null) {
            lblStatus.setText("Informe o nome e o vencimento da conta.");
            return;
        }

        BigDecimal valor = parseMoeda(txtValorConta.getText());
        Conta.Situacao situacao = cmbSituacaoConta.getValue() != null
                ? cmbSituacaoConta.getValue()
                : Conta.Situacao.NAO_PAGO;

        Conta conta = new Conta(
                null,
                usuario,
                nomeConta,
                valor,
                vencimento,
                situacao,
                txtCategoriaConta.getText().trim(),
                txtObservacoesConta.getText().trim()
        );

        contaRepository.salvar(conta);
        recarregarTabelaContas(usuario);
        limparCamposConta();
        lblStatus.setText("Conta salva para " + usuario.getNome() + ".");
    }

    private void carregarUsuarios() {
        carregarUsuarios(null);
    }

    private void carregarUsuarios(Long idParaSelecionar) {
        carregandoUsuarios = true;
        try {
            Usuario selecionadoAtual = cmbUsuarioConta.getSelectionModel().getSelectedItem();
            Long alvoId = (idParaSelecionar != null)
                    ? idParaSelecionar
                    : (selecionadoAtual != null ? selecionadoAtual.getId() : null);

            List<Usuario> frescos = usuarioRepository.listarTodos();
            usuarios.setAll(frescos);

            if (usuarios.isEmpty()) {
                cmbUsuarioConta.getSelectionModel().clearSelection();
                cmbUsuarioConta.setValue(null);
                atualizarCabecalhoUsuario(null);
                recarregarTabelaContas(null);
                return;
            }

            Usuario escolhido = usuarios.get(0);
            if (alvoId != null) {
                for (Usuario u : usuarios) {
                    if (alvoId.equals(u.getId())) {
                        escolhido = u;
                        break;
                    }
                }
            }

            cmbUsuarioConta.getSelectionModel().select(escolhido);
            cmbUsuarioConta.setValue(escolhido);
            cmbUsuarioConta.requestLayout();
        } finally {
            carregandoUsuarios = false;
        }
    }

    @FXML
    private void onAlternarSituacao() {
        Conta selecionada = tblContas.getSelectionModel().getSelectedItem();
        Usuario usuario = cmbUsuarioConta.getValue();
        if (selecionada == null || selecionada.getId() == null) {
            lblStatus.setText("Selecione uma conta na tabela.");
            return;
        }

        Long idUsuarioBruto = null;
        if (usuario != null && usuario.getId() != null) {
            idUsuarioBruto = usuario.getId();
        } else if (selecionada.getUsuario() != null && selecionada.getUsuario().getId() != null) {
            idUsuarioBruto = selecionada.getUsuario().getId();
        }

        if (idUsuarioBruto == null) {
            lblStatus.setText("Usuário da conta não identificado.");
            return;
        }

        final Long idUsuario = idUsuarioBruto;
        final Long idConta = selecionada.getId();
        Conta.Situacao atual = selecionada.getSituacao() != null
                ? selecionada.getSituacao()
                : Conta.Situacao.NAO_PAGO;
        Conta.Situacao nova = atual == Conta.Situacao.PAGO
                ? Conta.Situacao.NAO_PAGO
                : Conta.Situacao.PAGO;

        try {
            contaRepository.alterarSituacao(idConta, nova);

            carregarUsuarios(idUsuario);
            Usuario usuarioAtualizado = cmbUsuarioConta.getValue();
            recarregarTabelaContas(usuarioAtualizado);

            if (usuarioAutenticado != null && idUsuario.equals(usuarioAutenticado.getId())) {
                usuarios.stream()
                        .filter(u -> idUsuario.equals(u.getId()))
                        .findFirst()
                        .ifPresent(u -> {
                            usuarioAutenticado = u;
                            preencherFormularioUsuario(u);
                        });
                recarregarContasEdicao();
            }

            tblContas.getItems().stream()
                    .filter(c -> idConta.equals(c.getId()))
                    .findFirst()
                    .ifPresent(c -> tblContas.getSelectionModel().select(c));

            lblStatus.setText("Situação alterada para " + nova + " e carteira atualizada.");
        } catch (IllegalStateException e) {
            carregarUsuarios(idUsuario);
            recarregarTabelaContas(cmbUsuarioConta.getValue());
            tblContas.getItems().stream()
                    .filter(c -> idConta.equals(c.getId()))
                    .findFirst()
                    .ifPresent(c -> tblContas.getSelectionModel().select(c));
            lblStatus.setText(e.getMessage());
        } catch (Exception e) {
            lblStatus.setText("Erro ao alterar situação: " + e.getMessage());
        }
    }

    @FXML
    private void onExcluirConta() {
        Conta selecionada = tblContas.getSelectionModel().getSelectedItem();
        Usuario usuario = cmbUsuarioConta.getValue();
        if (selecionada == null || usuario == null) {
            lblStatus.setText("Selecione uma conta para excluir.");
            return;
        }

        contaRepository.excluir(selecionada);
        recarregarTabelaContas(usuario);
        lblStatus.setText("Conta removida.");
    }

    private void recarregarTabelaContas(Usuario usuario) {
        contas.clear();
        if (usuario != null && usuario.getId() != null) {
            List<Conta> ordenadas = new ArrayList<>(contaRepository.listarPorUsuario(usuario.getId()));
            Collections.sort(ordenadas);
            contas.addAll(ordenadas);
        }
    }

    private void atualizarCabecalhoUsuario(Usuario usuario) {
        if (usuario == null) {
            lblUsuarioAtivo.setText("Usuário: nenhum selecionado");
        } else {
            BigDecimal carteira = usuario.getCarteira() != null ? usuario.getCarteira() : BigDecimal.ZERO;
            lblUsuarioAtivo.setText("Usuário: " + usuario.getNome() + " | Carteira: R$ " + carteira.toPlainString());
        }
    }

    @FXML
    private void onLimparPeriodoImpressao() {
        dpImpressaoInicio.setValue(null);
        dpImpressaoFim.setValue(null);
        lblStatusEdicao.setText("Filtro de impressão resetado para o mês atual.");
    }

    @FXML
    private void onImprimirContas() {
        if (usuarioAutenticado == null || usuarioAutenticado.getId() == null) {
            lblStatusEdicao.setText("Faça login para imprimir as contas.");
            return;
        }

        LocalDate inicio = dpImpressaoInicio != null ? dpImpressaoInicio.getValue() : null;
        LocalDate fim = dpImpressaoFim != null ? dpImpressaoFim.getValue() : null;
        YearMonth mesAtual = YearMonth.now();

        String descricaoPeriodo;
        if (inicio == null && fim == null) {
            inicio = mesAtual.atDay(1);
            fim = mesAtual.atEndOfMonth();
            descricaoPeriodo = "Mês atual (" + mesAtual + ")";
        } else if (inicio != null && fim == null) {
            fim = YearMonth.from(inicio).atEndOfMonth();
            descricaoPeriodo = inicio + " até " + fim;
        } else if (inicio == null) {
            inicio = YearMonth.from(fim).atDay(1);
            descricaoPeriodo = inicio + " até " + fim;
        } else {
            if (inicio.isAfter(fim)) {
                LocalDate temp = inicio;
                inicio = fim;
                fim = temp;
            }
            descricaoPeriodo = inicio + " até " + fim;
        }

        final LocalDate dataInicio = inicio;
        final LocalDate dataFim = fim;

        List<Conta> todas = contaRepository.listarPorUsuario(usuarioAutenticado.getId());
        List<Conta> filtradas = todas.stream()
                .filter(c -> c.getVencimento() != null)
                .filter(c -> !c.getVencimento().isBefore(dataInicio) && !c.getVencimento().isAfter(dataFim))
                .sorted()
                .toList();

        BigDecimal totalGeral = filtradas.stream()
                .map(c -> c.getValor() != null ? c.getValor() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            lblStatusEdicao.setText("Nenhuma impressora disponível no sistema.");
            return;
        }

        if (!job.showPrintDialog(mainTabPane.getScene().getWindow())) {
            job.cancelJob();
            lblStatusEdicao.setText("Impressão cancelada.");
            return;
        }

        PageLayout pageLayout = job.getJobSettings().getPageLayout();
        VBox folha = montarFolhaImpressao(
                usuarioAutenticado,
                descricaoPeriodo,
                filtradas,
                totalGeral,
                pageLayout.getPrintableWidth()
        );

        new Scene(folha);
        folha.applyCss();
        folha.layout();

        double escalaX = pageLayout.getPrintableWidth() / Math.max(1, folha.getBoundsInLocal().getWidth());
        double escalaY = pageLayout.getPrintableHeight() / Math.max(1, folha.getBoundsInLocal().getHeight());
        double escala = Math.min(1.0, Math.min(escalaX, escalaY));
        if (escala < 1.0) {
            folha.getTransforms().add(new Scale(escala, escala, 0, 0));
        }

        boolean enviou = job.printPage(pageLayout, folha);
        if (enviou && job.endJob()) {
            lblStatusEdicao.setText("Relatório enviado (" + descricaoPeriodo + "). Escolha a pasta no diálogo do PDF.");
        } else {
            job.cancelJob();
            lblStatusEdicao.setText("Falha ao enviar página para a impressora/PDF.");
        }
    }

    private VBox montarFolhaImpressao(
            Usuario u,
            String periodo,
            List<Conta> contasRelatorio,
            BigDecimal total,
            double larguraUtil
    ) {
        double larguraTexto = Math.max(200, larguraUtil - 32);

        VBox folha = new VBox(8);
        folha.setPrefWidth(larguraUtil);
        folha.setMinWidth(larguraUtil);
        folha.setMaxWidth(larguraUtil);
        folha.setMinHeight(Region.USE_PREF_SIZE);
        folha.setStyle("-fx-padding: 16; -fx-background-color: white;");

        Text titulo = new Text("Relatório de Contas");
        titulo.setWrappingWidth(larguraTexto);
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #111;");

        String renda = u.getRendaMensal() != null ? "R$ " + u.getRendaMensal().toPlainString() : "R$ 0.00";
        String carteira = u.getCarteira() != null ? "R$ " + u.getCarteira().toPlainString() : "R$ 0.00";
        String endereco = (u.getEndereco() != null && !u.getEndereco().isBlank()) ? u.getEndereco() : "-";

        Text cabecalho = new Text(
                "Usuário: " + u.getNome() + " | E-mail: " + u.getEmail() + "\n" +
                "Renda mensal: " + renda + " | Carteira: " + carteira + "\n" +
                "Endereço: " + endereco + "\n" +
                "Período de vencimento: " + periodo
        );
        cabecalho.setWrappingWidth(larguraTexto);
        cabecalho.setStyle("-fx-font-size: 11px; -fx-fill: #222;");

        folha.getChildren().addAll(titulo, cabecalho, new Separator());

        if (contasRelatorio.isEmpty()) {
            Text vazio = new Text("Nenhuma conta no período.");
            vazio.setWrappingWidth(larguraTexto);
            folha.getChildren().add(vazio);
        } else {
            for (Conta c : contasRelatorio) {
                String valor = c.getValor() != null ? "R$ " + c.getValor().toPlainString() : "R$ 0.00";
                String venc = c.getVencimento() != null ? c.getVencimento().toString() : "";
                String sit = c.getSituacao() != null ? c.getSituacao().name() : "";
                String cat = (c.getCategoria() != null && !c.getCategoria().isBlank()) ? c.getCategoria() : "-";

                Text linha = new Text(
                        c.getNome() + " | " + cat + " | " + venc + " | " + sit + " | " + valor
                );
                linha.setWrappingWidth(larguraTexto);
                linha.setStyle("-fx-font-size: 11px; -fx-fill: #222;");
                folha.getChildren().add(linha);
            }
        }

        folha.getChildren().add(new Separator());
        Text rodape = new Text("Total no período: R$ " + total.toPlainString());
        rodape.setWrappingWidth(larguraTexto);
        rodape.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-fill: #111;");
        folha.getChildren().add(rodape);

        return folha;
    }

    public void saida(){
        System.exit(0);
    }

    private void limparCamposConta() {
        txtNomeConta.clear();
        txtValorConta.clear();
        dpVencimentoConta.setValue(null);
        cmbSituacaoConta.setValue(Conta.Situacao.NAO_PAGO);
        txtCategoriaConta.clear();
        txtObservacoesConta.clear();
    }

    private BigDecimal parseMoeda(String texto) {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        String normalizado = texto.trim().replace(",", ".");
        try {
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
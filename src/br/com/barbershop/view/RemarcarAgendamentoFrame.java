package br.com.barbershop.view;

import br.com.barbershop.controller.AgendamentoController;
import br.com.barbershop.util.BotaoArredondado;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class RemarcarAgendamentoFrame extends JFrame {

    private int idAgendamento;
    private JFormattedTextField campoData;
    private JFormattedTextField campoHora;
    private JLabel mensagem;
    private Runnable aoRemarcar;

    public RemarcarAgendamentoFrame(
            int idAgendamento,
            Runnable aoRemarcar
    ) {

        this.idAgendamento=idAgendamento;
        this.aoRemarcar=aoRemarcar;

        setTitle("Remarcar Agendamento");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(420,360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel =
                new JPanel(null);

        painel.setBackground(
                new Color(
                        25,
                        25,
                        25
                )
        );

        JPanel box =
                new JPanel(null);

        box.setBounds(
                40,
                35,
                320,
                220
        );

        box.setBackground(
                new Color(
                        35,
                        35,
                        35
                )
        );

        box.setBorder(
                BorderFactory.createLineBorder(
                        new Color(
                                255,
                                255,
                                255,
                                60
                        )
                )
        );

        JLabel titulo=
                new JLabel(
                        "Remarcar Agendamento",
                        SwingConstants.CENTER
                );

        titulo.setBounds(
                0,
                20,
                320,
                30
        );

        titulo.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        22
                )
        );

        titulo.setForeground(
                Color.WHITE
        );

        JLabel labelData=
                label(
                        "Nova data:"
                );

        labelData.setBounds(
                35,
                65,
                250,
                20
        );

        campoData =
                criarCampoMascara(
                        "##/##/####"
                );

        campoData.setBounds(
                35,
                90,
                250,
                35
        );

        JLabel labelHora=
                label(
                        "Novo horário:"
                );

        labelHora.setBounds(
                35,
                130,
                250,
                20
        );

        campoHora=
                criarCampoMascara(
                        "##:##"
                );

        campoHora.setBounds(
                35,
                155,
                250,
                35
        );

        mensagem =
                new JLabel(
                        "",
                        SwingConstants.CENTER
                );

        mensagem.setBounds(
                35,
                195,
                250,
                20
        );

        mensagem.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        mensagem.setForeground(
                new Color(
                        255,
                        130,
                        130
                )
        );

        JButton btnSalvar=
                new BotaoArredondado(
                        "Salvar"
                );

        btnSalvar.setBounds(
                70,
                270,
                120,
                38
        );

        JButton btnCancelar=
                new BotaoArredondado(
                        "Cancelar"
                );

        btnCancelar.setBounds(
                205,
                270,
                120,
                38
        );

        box.add(titulo);
        box.add(labelData);
        box.add(campoData);
        box.add(labelHora);
        box.add(campoHora);
        box.add(mensagem);

        painel.add(box);
        painel.add(btnSalvar);
        painel.add(btnCancelar);

        btnSalvar.addActionListener(
                e->remarcar()
        );

        btnCancelar.addActionListener(
                e->dispose()
        );

        add(painel);

        setVisible(true);
    }

    private JLabel label(String texto){

        JLabel label=
                new JLabel(texto);

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        label.setForeground(
                Color.WHITE
        );

        return label;

    }

    private JFormattedTextField criarCampoMascara(String mascara){

        try{

            MaskFormatter formatter=
                    new MaskFormatter(
                            mascara
                    );

            formatter.setPlaceholderCharacter('_');

            JFormattedTextField campo=
                    new JFormattedTextField(
                            formatter
                    );

            campo.setFont(
                    new Font(
                            "Segoe UI",
                            Font.PLAIN,
                            14
                    )
            );

            campo.setBorder(
                    BorderFactory.createEmptyBorder(
                            0,
                            12,
                            0,
                            12
                    )
            );

            campo.setBackground(
                    Color.WHITE
            );

            campo.setForeground(
                    Color.BLACK
            );

            return campo;

        }catch(Exception e){

            return new JFormattedTextField();

        }

    }

    private void remarcar(){

        String novaData=
                campoData.getText().trim();

        String novaHora=
                campoHora.getText().trim();

        mensagem.setForeground(
                new Color(
                        255,
                        130,
                        130
                )
        );

        if(novaData.contains("_")){
            mensagem.setText("Digite a data completa.");
            return;
        }

        if(!dataValida(novaData)){
            mensagem.setText("Digite uma data válida.");
            return;
        }

        if(dataPassada(novaData)){
            mensagem.setText("Data passada não permitida.");
            return;
        }

        if(novaHora.contains("_")){
            mensagem.setText("Digite a hora completa.");
            return;
        }

        if(!horaValida(novaHora)){
            mensagem.setText("Digite uma hora válida.");
            return;
        }

        if(horarioPassado(
                novaData,
                novaHora
        )){
            mensagem.setText(
                    "Horário passado não permitido."
            );

            return;
        }

        try{

            AgendamentoController controller =
                    new AgendamentoController();

            controller.remarcar(
                    idAgendamento,
                    novaData,
                    novaHora
            );

            if(aoRemarcar!=null){
                aoRemarcar.run();
            }

            dispose();

        }catch(RuntimeException e){

            mensagem.setText(
                    e.getMessage()
            );

            if(e.getMessage()!=null
                    &&
                    e.getMessage().contains(
                            "Próximo horário disponível:"
                    )
            ){

                String[] partes=
                        e.getMessage()
                                .split(
                                        "Próximo horário disponível:"
                                );

                if(partes.length>1){

                    String proximo=
                            partes[1].trim();

                    if(!proximo.equals(
                            "Sem horários livres"
                    )){

                        campoHora.setText(
                                proximo
                        );

                    }

                }

            }

        }

    }

    private boolean dataValida(String data){

        try{

            DateTimeFormatter formatter=
                    DateTimeFormatter
                            .ofPattern(
                                    "dd/MM/uuuu"
                            )
                            .withResolverStyle(
                                    ResolverStyle.STRICT
                            );

            LocalDate.parse(
                    data,
                    formatter
            );

            return true;

        }catch(Exception e){

            return false;

        }

    }

    private boolean dataPassada(String data){

        DateTimeFormatter formatter=
                DateTimeFormatter
                        .ofPattern(
                                "dd/MM/uuuu"
                        )
                        .withResolverStyle(
                                ResolverStyle.STRICT
                        );

        LocalDate dataInformada=
                LocalDate.parse(
                        data,
                        formatter
                );

        return dataInformada.isBefore(
                LocalDate.now()
        );

    }

    private boolean horaValida(String hora){

        try{

            String[] partes=
                    hora.split(":");

            int h=
                    Integer.parseInt(
                            partes[0]
                    );

            int m=
                    Integer.parseInt(
                            partes[1]
                    );

            return h>=0
                    &&
                    h<=23
                    &&
                    m>=0
                    &&
                    m<=59;

        }catch(Exception e){

            return false;

        }

    }

    private boolean horarioPassado(
            String data,
            String hora
    ){

        DateTimeFormatter formatter=
                DateTimeFormatter
                        .ofPattern(
                                "dd/MM/uuuu"
                        )
                        .withResolverStyle(
                                ResolverStyle.STRICT
                        );

        LocalDate dataInformada=
                LocalDate.parse(
                        data,
                        formatter
                );

        LocalTime horaInformada=
                LocalTime.parse(
                        hora
                );

        return dataInformada
                .isEqual(
                        LocalDate.now()
                )
                &&
                horaInformada
                        .isBefore(
                                LocalTime.now()
                        );

    }

}
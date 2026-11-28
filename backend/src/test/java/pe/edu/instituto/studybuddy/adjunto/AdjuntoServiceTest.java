package pe.edu.instituto.studybuddy.adjunto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AdjuntoServiceTest {

    @Test
    void reconoceImagenesPorSusPrimerosBytes() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
        byte[] pdf = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

        assertThat(AdjuntoService.detectarTipo(png)).isEqualTo("image/png");
        assertThat(AdjuntoService.detectarTipo(jpg)).isEqualTo("image/jpeg");
        assertThat(AdjuntoService.detectarTipo(webp)).isEqualTo("image/webp");
        assertThat(AdjuntoService.detectarTipo(pdf)).isNull();
    }
}

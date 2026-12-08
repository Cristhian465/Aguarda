#include <Arduino.h>
#include <BluetoothSerial.h>
#include <Preferences.h>
#include <math.h>

static constexpr uint8_t PIN_TRIG = 25;
static constexpr uint8_t PIN_ECHO = 27;
static constexpr uint32_t TIEMPO_ECO_MAX_US = 25000;
static constexpr uint32_t INTERVALO_MS = 1000;
static constexpr uint8_t MUESTRAS_CALIBRACION = 10;

BluetoothSerial serialBt;
Preferences memoria;

struct Puntos {
  float vacio;
  float uno;
  float dos;
};

Puntos puntos = {-1.0f, -1.0f, -1.0f};
String comando;
String puntoEnCaptura;
float sumaCaptura = 0.0f;
uint8_t numeroMuestras = 0;
uint32_t ultimaLecturaMs = 0;
bool habiaCliente = false;

bool puntoValido(float valor) {
  return isfinite(valor) && valor > 0.0f;
}

bool puntosValidos(const Puntos &p) {
  if ((p.vacio != -1.0f && !puntoValido(p.vacio)) ||
      (p.uno != -1.0f && !puntoValido(p.uno)) ||
      (p.dos != -1.0f && !puntoValido(p.dos))) return false;
  if (p.uno > 0 && (p.vacio <= 0 || p.vacio <= p.uno)) return false;
  if (p.dos > 0 && (p.uno <= 0 || p.uno <= p.dos)) return false;
  return true;
}

void enviar(const String &linea) {
  Serial.println(linea);
  if (serialBt.hasClient()) serialBt.println(linea);
}

String textoPunto(float valor) {
  return puntoValido(valor) ? String(valor, 2) : String("-");
}

void enviarPuntos() {
  enviar("PUNTOS," + textoPunto(puntos.vacio) + "," + textoPunto(puntos.uno) + "," + textoPunto(puntos.dos));
}

bool guardarPuntos(const Puntos &nuevos) {
  if (!puntosValidos(nuevos)) return false;
  if (memoria.putBytes("puntos", &nuevos, sizeof(nuevos)) != sizeof(nuevos)) return false;
  puntos = nuevos;
  return true;
}

float medirDistanciaCm() {
  digitalWrite(PIN_TRIG, LOW);
  delayMicroseconds(3);
  digitalWrite(PIN_TRIG, HIGH);
  delayMicroseconds(10);
  digitalWrite(PIN_TRIG, LOW);
  const uint32_t duracion = pulseIn(PIN_ECHO, HIGH, TIEMPO_ECO_MAX_US);
  return duracion == 0 ? NAN : duracion * 0.0343f / 2.0f;
}

float distanciaPromedioCm() {
  float suma = 0.0f;
  uint8_t muestras = 0;
  for (uint8_t intento = 0; intento < 5; ++intento) {
    const float distancia = medirDistanciaCm();
    if (puntoValido(distancia)) {
      suma += distancia;
      ++muestras;
    }
    delay(35);
  }
  return muestras == 0 ? NAN : suma / muestras;
}

float calcularLitros(float distancia) {
  if (!puntoValido(puntos.dos)) return NAN;
  if (distancia >= puntos.vacio) return 0.0f;
  if (distancia >= puntos.uno) return (puntos.vacio - distancia) / (puntos.vacio - puntos.uno);
  if (distancia >= puntos.dos) return 1.0f + (puntos.uno - distancia) / (puntos.uno - puntos.dos);
  return 2.0f;
}

void iniciarCalibracion(const String &punto) {
  if (!puntoEnCaptura.isEmpty()) {
    enviar("ERROR,Ya hay una calibracion en curso");
    return;
  }
  if (punto == "BORRAR") {
    const Puntos vacios = {-1.0f, -1.0f, -1.0f};
    if (!guardarPuntos(vacios)) enviar("ERROR,No se pudo borrar la calibracion");
    else {
      enviar("OK,Calibracion borrada");
      enviarPuntos();
    }
    return;
  }
  if (punto != "VACIO" && punto != "1L" && punto != "2L") {
    enviar("ERROR,Punto de calibracion desconocido");
    return;
  }
  if ((punto == "1L" && !puntoValido(puntos.vacio)) ||
      (punto == "2L" && !puntoValido(puntos.uno))) {
    enviar("ERROR,Calibra en orden vacio luego 1L y luego 2L");
    return;
  }
  puntoEnCaptura = punto;
  sumaCaptura = 0.0f;
  numeroMuestras = 0;
  enviar("PROGRESO," + punto + ",0");
}

void procesarComando(String linea) {
  linea.trim();
  if (linea == "ESTADO") enviarPuntos();
  else if (linea.startsWith("CAL,")) iniciarCalibracion(linea.substring(4));
  else enviar("ERROR,Comando desconocido");
}

void procesarMuestra(float distancia) {
  if (puntoEnCaptura.isEmpty()) return;
  sumaCaptura += distancia;
  ++numeroMuestras;
  enviar("PROGRESO," + puntoEnCaptura + "," + String(numeroMuestras));
  if (numeroMuestras < MUESTRAS_CALIBRACION) return;

  const float promedio = sumaCaptura / MUESTRAS_CALIBRACION;
  Puntos nuevos = puntos;
  if (puntoEnCaptura == "VACIO") nuevos = {promedio, -1.0f, -1.0f};
  else if (puntoEnCaptura == "1L") nuevos = {puntos.vacio, promedio, -1.0f};
  else nuevos.dos = promedio;

  if (!puntosValidos(nuevos)) {
    enviar("ERROR,La distancia debe bajar al subir el nivel de agua");
  } else if (!guardarPuntos(nuevos)) {
    enviar("ERROR,No se pudo guardar la calibracion");
  } else {
    enviar("OK,Punto " + puntoEnCaptura + " guardado");
    enviarPuntos();
  }
  puntoEnCaptura = "";
}

void setup() {
  Serial.begin(115200);
  pinMode(PIN_TRIG, OUTPUT);
  pinMode(PIN_ECHO, INPUT);
  if (!memoria.begin("aguarda-tanque", false)) {
    Serial.println("ERROR,No se pudo abrir la memoria de calibracion");
    while (true) delay(1000);
  }
  if (memoria.isKey("puntos")) {
    Puntos guardados;
    if (memoria.getBytesLength("puntos") != sizeof(guardados) ||
        memoria.getBytes("puntos", &guardados, sizeof(guardados)) != sizeof(guardados) ||
        !puntosValidos(guardados)) {
      Serial.println("ERROR,Calibracion guardada invalida; borra y calibra nuevamente");
    } else {
      puntos = guardados;
    }
  }
  serialBt.enableSSP(false, false);
  if (!serialBt.begin("Aguarda-Tanque")) {
    Serial.println("ERROR,No se pudo iniciar Bluetooth clasico");
    while (true) delay(1000);
  }
  Serial.println("Bluetooth clasico listo: vincula Aguarda-Tanque");
  enviarPuntos();
}

void loop() {
  const bool hayCliente = serialBt.hasClient();
  if (habiaCliente && !hayCliente && !puntoEnCaptura.isEmpty()) {
    puntoEnCaptura = "";
    Serial.println("Calibracion cancelada: Bluetooth desconectado");
  }
  habiaCliente = hayCliente;
  while (serialBt.available()) {
    const char c = static_cast<char>(serialBt.read());
    if (c == '\n') {
      procesarComando(comando);
      comando = "";
    } else if (c != '\r') {
      if (comando.length() < 60) comando += c;
      else {
        comando = "";
        enviar("ERROR,Comando demasiado largo");
      }
    }
  }
  if (millis() - ultimaLecturaMs < INTERVALO_MS) return;
  ultimaLecturaMs = millis();

  const float distancia = distanciaPromedioCm();
  if (!puntoValido(distancia)) {
    if (!puntoEnCaptura.isEmpty()) puntoEnCaptura = "";
    enviar("ERROR,Sin eco del sensor");
    return;
  }
  procesarMuestra(distancia);
  const float litros = calcularLitros(distancia);
  enviar("DATOS," + String(distancia, 2) + "," + (isfinite(litros) ? String(litros, 3) : String("-")));
}

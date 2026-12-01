import { useState, useEffect } from "react";
import {
  useMsal,
  AuthenticatedTemplate,
  UnauthenticatedTemplate,
} from "@azure/msal-react";
import { loginRequest, BFF_URL } from "./authConfig";

export default function App() {
  const { instance, accounts } = useMsal();
  const [statusMsg, setStatusMsg] = useState("");
  const [categoriasCat, setCategoriasCat] = useState([]);
  const [categoriasSol, setCategoriasSol] = useState([]);
  const [solicitudesV2, setSolicitudesV2] = useState([]);
  const [seguimiento, setSeguimiento] = useState([]);
  const [prioridades, setPrioridades] = useState([]);
  const [auditoriaPrio, setAuditoriaPrio] = useState([]);

  const [catNombre, setCatNombre] = useState("");
  const [catDesc, setCatDesc] = useState("");
  const [solTitulo, setSolTitulo] = useState("");
  const [solCatId, setSolCatId] = useState("");
  const [solPrioridad, setSolPrioridad] = useState("ALTA");
  const [prioNombre, setPrioNombre] = useState("");
  const [prioNivel, setPrioNivel] = useState(1);

  const handleLogin = () => instance.loginRedirect(loginRequest);
  const handleLogout = () => instance.logoutRedirect();

  const getToken = async () => {
    const response = await instance.acquireTokenSilent({
      ...loginRequest,
      account: accounts[0],
    });
    return response.accessToken || response.idToken;
  };

  const apiFetch = async (path, options = {}) => {
    const token = await getToken();
    const res = await fetch(`${BFF_URL}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
        ...(options.headers || {}),
      },
    });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) throw new Error(data?.message || `HTTP ${res.status}`);
    return data;
  };

  const probarAccesoSinToken = async () => {
    try {
      const res = await fetch(`${BFF_URL}/api/v1/categorias`);
      setStatusMsg(
        `Prueba Sin Token -> HTTP ${res.status} (${
          res.status === 401 ? "Rechazado correctamente" : "Revisar seguridad"
        })`
      );
    } catch (err) {
      setStatusMsg(`Error de red probando sin token: ${err.message}`);
    }
  };

  const cargarDatos = async () => {
    try {
      const [cCat, cSol, sV2, seg, prios, aud] = await Promise.all([
        apiFetch("/api/v1/categorias"),
        apiFetch("/api/v1/solicitudes/categorias-sincronizadas"),
        apiFetch("/api/v2/solicitudes"),
        apiFetch("/api/v1/solicitudes/seguimiento"),
        apiFetch("/api/v1/prioridades"),
        apiFetch("/api/v1/prioridades/auditoria"),
      ]);
      setCategoriasCat(cCat);
      setCategoriasSol(cSol);
      setSolicitudesV2(sV2);
      setSeguimiento(seg);
      setPrioridades(prios);
      setAuditoriaPrio(aud);
      if (cSol.length > 0 && !solCatId) setSolCatId(String(cSol[0].id));
    } catch (err) {
      setStatusMsg(`Error cargando datos: ${err.message}`);
    }
  };

  useEffect(() => {
    if (accounts.length > 0) cargarDatos();
  }, [accounts]);

  const crearCategoria = async (e) => {
    e.preventDefault();
    try {
      await apiFetch("/api/v1/categorias", {
        method: "POST",
        body: JSON.stringify({ nombre: catNombre, descripcion: catDesc }),
      });
      setCatNombre("");
      setCatDesc("");
      setStatusMsg("Categoria creada en Catalogo y enviada por RabbitMQ.");
      setTimeout(cargarDatos, 600);
    } catch (err) {
      setStatusMsg(`Error creando categoria: ${err.message}`);
    }
  };

  const crearSolicitud = async (e) => {
    e.preventDefault();
    try {
      await apiFetch("/api/v1/solicitudes", {
        method: "POST",
        body: JSON.stringify({
          titulo: solTitulo,
          descripcion: "Creada desde React",
          categoriaId: Number(solCatId),
          prioridad: solPrioridad,
        }),
      });
      setSolTitulo("");
      setStatusMsg("Solicitud creada y evento Kafka publicado.");
      setTimeout(cargarDatos, 600);
    } catch (err) {
      setStatusMsg(`Error creando solicitud: ${err.message}`);
    }
  };

  const cambiarEstado = async (id, estadoNuevo) => {
    try {
      await apiFetch(`/api/v1/solicitudes/${id}/estado`, {
        method: "PATCH",
        body: JSON.stringify({ estadoNuevo }),
      });
      setStatusMsg(`Estado de solicitud #${id} actualizado a ${estadoNuevo} (Kafka).`);
      setTimeout(cargarDatos, 600);
    } catch (err) {
      setStatusMsg(`Error cambiando estado: ${err.message}`);
    }
  };

  const crearPrioridad = async (e) => {
    e.preventDefault();
    try {
      await apiFetch("/api/v1/prioridades", {
        method: "POST",
        body: JSON.stringify({ nombre: prioNombre, nivel: Number(prioNivel) }),
      });
      setPrioNombre("");
      cargarDatos();
    } catch (err) {
      setStatusMsg(`Error: ${err.message}`);
    }
  };

  const renombrarPrioridad = async (id, nombreActual) => {
    const nuevo = window.prompt("Nuevo nombre para la prioridad:", nombreActual);
    if (!nuevo) return;
    try {
      await apiFetch(`/api/v1/prioridades/${id}/nombre`, {
        method: "PUT",
        body: JSON.stringify({ nombreNuevo: nuevo }),
      });
      setStatusMsg(`Nombre de prioridad #${id} actualizado (Evento Kafka enviado).`);
      setTimeout(cargarDatos, 600);
    } catch (err) {
      setStatusMsg(`Error renombrando prioridad: ${err.message}`);
    }
  };

  return (
    <div style={{ fontFamily: "system-ui, sans-serif", maxWidth: 1100, margin: "20px auto", padding: "0 16px" }}>
      <header style={{ display: "flex", justifyContent: "space-between", alignItems: "center", borderBottom: "1px solid #ccc", paddingBottom: 12 }}>
        <h2>MesaTech Cloud - EP3 (Kafka + RabbitMQ + Entra ID)</h2>
        <div style={{ display: "flex", gap: 8 }}>
          <button onClick={probarAccesoSinToken}>Probar 401 Sin Token</button>
          <AuthenticatedTemplate>
            <button onClick={cargarDatos}>Refrescar Datos</button>
            <button onClick={handleLogout}>Cerrar Sesion ({accounts[0]?.username})</button>
          </AuthenticatedTemplate>
          <UnauthenticatedTemplate>
            <button onClick={handleLogin}>Iniciar Sesion Microsoft</button>
          </UnauthenticatedTemplate>
        </div>
      </header>

      {statusMsg && (
        <div style={{ background: "#eef6ff", border: "1px solid #99c2ff", padding: 10, marginTop: 12 }}>
          <strong>Estado:</strong> {statusMsg}
        </div>
      )}

      <UnauthenticatedTemplate>
        <p style={{ marginTop: 24 }}>Inicia sesion con Azure Entra ID para operar sobre rutas protegidas del BFF.</p>
      </UnauthenticatedTemplate>

      <AuthenticatedTemplate>
        <section style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 20, marginTop: 20 }}>
          <div style={{ border: "1px solid #ddd", padding: 14 }}>
            <h3>1. Categorias (Catalogo -&gt; RabbitMQ -&gt; Solicitudes)</h3>
            <form onSubmit={crearCategoria} style={{ display: "flex", gap: 8, marginBottom: 12 }}>
              <input placeholder="Nombre categoria" value={catNombre} onChange={(e) => setCatNombre(e.target.value)} required />
              <input placeholder="Descripcion" value={catDesc} onChange={(e) => setCatDesc(e.target.value)} />
              <button type="submit">Crear</button>
            </form>
            <p><strong>Catalogo RDS ({categoriasCat.length}):</strong> {categoriasCat.map((c) => `${c.id}:${c.nombre}`).join(", ")}</p>
            <p><strong>Solicitudes RDS Replica ({categoriasSol.length}):</strong> {categoriasSol.map((c) => `${c.id}:${c.nombre}`).join(", ")}</p>
          </div>

          <div style={{ border: "1px solid #ddd", padding: 14 }}>
            <h3>2. Prioridades (Topico Kafka: Cambio Nombre)</h3>
            <form onSubmit={crearPrioridad} style={{ display: "flex", gap: 8, marginBottom: 12 }}>
              <input placeholder="Nombre (ej. Alta)" value={prioNombre} onChange={(e) => setPrioNombre(e.target.value)} required />
              <input type="number" min="1" max="5" value={prioNivel} onChange={(e) => setPrioNivel(e.target.value)} style={{ width: 60 }} />
              <button type="submit">Crear</button>
            </form>
            <ul>
              {prioridades.map((p) => (
                <li key={p.id}>
                  #{p.id} <strong>{p.nombre}</strong> (Nivel {p.nivel}){" "}
                  <button onClick={() => renombrarPrioridad(p.id, p.nombre)}>Cambiar Nombre</button>
                </li>
              ))}
            </ul>
            <h4>Auditoria Kafka (RDS Catalogo):</h4>
            <ul>
              {auditoriaPrio.map((a) => (
                <li key={a.id}>
                  [{a.eventId}] "{a.nombreAnterior}" -&gt; "{a.nombreNuevo}" = <strong>{a.resultadoDecision}</strong> (P{a.particion}:O{a.offsetKafka})
                </li>
              ))}
            </ul>
          </div>
        </section>

        <section style={{ border: "1px solid #ddd", padding: 14, marginTop: 20 }}>
          <h3>3. Solicitudes (v2) y Seguimiento Kafka (Creacion y Estado)</h3>
          <form onSubmit={crearSolicitud} style={{ display: "flex", gap: 8, marginBottom: 14 }}>
            <input placeholder="Titulo solicitud" value={solTitulo} onChange={(e) => setSolTitulo(e.target.value)} required style={{ flex: 1 }} />
            <select value={solCatId} onChange={(e) => setSolCatId(e.target.value)} required>
              <option value="">Seleccione categoria...</option>
              {categoriasSol.map((c) => (
                <option key={c.id} value={c.id}>{c.nombre}</option>
              ))}
            </select>
            <select value={solPrioridad} onChange={(e) => setSolPrioridad(e.target.value)}>
              <option value="ALTA">ALTA</option>
              <option value="MEDIA">MEDIA</option>
              <option value="BAJA">BAJA</option>
            </select>
            <button type="submit">Registrar Solicitud</button>
          </form>

          <table border="1" cellPadding="6" style={{ width: "100%", borderCollapse: "collapse" }}>
            <thead>
              <tr>
                <th>ID</th>
                <th>Titulo</th>
                <th>Categoria (v2)</th>
                <th>Prioridad</th>
                <th>SLA (v2)</th>
                <th>Estado</th>
                <th>Acciones Estado (Kafka)</th>
              </tr>
            </thead>
            <tbody>
              {solicitudesV2.map((s) => (
                <tr key={s.id}>
                  <td>{s.id}</td>
                  <td>{s.titulo}</td>
                  <td>{s.categoriaNombre}</td>
                  <td>{s.prioridad}</td>
                  <td>{s.slaHorasEstimado}h</td>
                  <td><strong>{s.estado}</strong></td>
                  <td style={{ display: "flex", gap: 4 }}>
                    <button onClick={() => cambiarEstado(s.id, "EN_PROCESO")}>En Proceso</button>
                    <button onClick={() => cambiarEstado(s.id, "RESUELTA")}>Resuelta</button>
                    <button onClick={() => cambiarEstado(s.id, "CERRADA")}>Cerrada</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          <h4 style={{ marginTop: 14 }}>Decisiones Kafka Creacion (RDS Solicitudes):</h4>
          <ul>
            {seguimiento.map((seg) => (
              <li key={seg.id}>
                Sol #{seg.solicitudId} [{seg.eventId}] -&gt; <strong>{seg.tipoAtencion}</strong> (Particion {seg.particion}, Offset {seg.offsetKafka})
              </li>
            ))}
          </ul>
        </section>
      </AuthenticatedTemplate>
    </div>
  );
}
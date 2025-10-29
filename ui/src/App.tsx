import React, { useEffect, useRef, useState } from 'react'
import BpmnViewer from 'bpmn-js/lib/Modeler'

type Analysis = {
  type: string
  title: string
  warnings: string[]
  endpointsOrTasks: string[]
}

export default function App() {
  const [openapi, setOpenapi] = useState<Analysis | null>(null)
  const [bpmn, setBpmn] = useState<Analysis | null>(null)
  const canvasRef = useRef<HTMLDivElement>(null)
  const viewerRef = useRef<any>(null)

  useEffect(() => {
    viewerRef.current = new BpmnViewer({
      container: canvasRef.current!
    })
    return () => viewerRef.current?.destroy?.()
  }, [])

  const upload = async (url: string, file: File, setter: (a: any) => void) => {
    const fd = new FormData()
    fd.append('file', file)
    const res = await fetch(url, { method: 'POST', body: fd })
    if (!res.ok) {
      alert('Upload failed: ' + res.status)
      return
    }
    const json = await res.json()
    setter(json)
  }

  const onOpenApi = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0]
    if (f) await upload('http://localhost:8080/api/import/openapi', f, setOpenapi)
  }

  const onBpmn = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0]
    if (f) {
      await upload('http://localhost:8080/api/import/bpmn', f, setBpmn)
      const text = await f.text()
      await viewerRef.current.importXML(text)
      const canvas = viewerRef.current.get('canvas')
      canvas.zoom('fit-viewport', 'auto')
    }
  }

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', height: '100vh' }}>
      <div style={{ padding: 16, overflow: 'auto' }}>
        <h2>Импорт артефактов</h2>
        <div>
          <label>
            <b>OpenAPI</b>: <input type="file" accept=".yaml,.yml,.json" onChange={onOpenApi}/>
          </label>
        </div>
        <div style={{ marginTop: 8 }}>
          <label>
            <b>BPMN</b>: <input type="file" accept=".bpmn,.xml" onChange={onBpmn}/>
          </label>
        </div>

        <div style={{ marginTop: 16 }}>
          <h3>OpenAPI анализ</h3>
          {!openapi ? <i>Не загружено</i> :
            <div>
              <div><b>Название:</b> {openapi.title}</div>
              <div><b>Warnings:</b> {openapi.warnings?.length || 0}</div>
              <details>
                <summary>Endpoints</summary>
                <ul>
                  {openapi.endpointsOrTasks.map((e, i) => <li key={i}>{e}</li>)}
                </ul>
              </details>
            </div>}
        </div>

        <div style={{ marginTop: 16 }}>
          <h3>BPMN анализ</h3>
          {!bpmn ? <i>Не загружено</i> :
            <div>
              <div><b>Название:</b> {bpmn.title}</div>
              <div><b>Tasks:</b> {bpmn.endpointsOrTasks?.length || 0}</div>
              <details>
                <summary>Список задач</summary>
                <ul>
                  {bpmn.endpointsOrTasks.map((t, i) => <li key={i}>{t}</li>)}
                </ul>
              </details>
            </div>}
        </div>
      </div>

      <div style={{ borderLeft: '1px solid #ddd' }}>
        <div ref={canvasRef} style={{ width: '100%', height: '100%' }} />
      </div>
    </div>
  )
}
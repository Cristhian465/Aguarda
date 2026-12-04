-- Extensión aditiva del modo familia. Solo la RPC accede al historial.
create table if not exists public.guardian_aporte (
    hogar text not null references public.familia_hogar(familia_hash) on delete cascade,
    clave text not null, mision text not null, dia date not null, autor_id uuid not null,
    apodo text not null, activo boolean not null, revision integer not null,
    primary key (hogar, clave)
);
alter table public.guardian_aporte enable row level security;
revoke all on public.guardian_aporte from public, anon, authenticated;

create or replace function public.guardian_sincronizar(p_secreto uuid, p_miembro uuid, p_aportes jsonb)
returns jsonb language plpgsql security definer set search_path = '' as $$
declare
    h text := public.familia_hash(p_secreto);
    nombre text;
    e jsonb;
    m text;
    d date;
    inicio date;
    k text;
    compartida boolean;
    completar boolean;
    registros integer;
begin
    perform public.familia_exigir_miembro(h, p_miembro);
    select apodo into strict nombre from public.familia_miembro where familia_hash=h and miembro_id=p_miembro;
    if jsonb_typeof(p_aportes) is distinct from 'array' or jsonb_array_length(p_aportes)>100 then
        raise exception 'Lote inválido';
    end if;
    for e in select value from jsonb_array_elements(p_aportes) order by ((value->>'mision') in ('MES','FAMILIA')) loop
        m := e->>'mision';
        d := (e->>'fecha')::date;
        if m not in ('LEGADO_CARGA','LEGADO_DUCHA','LEGADO_REUSO','TAPA','GRIFO','DUCHA','CARGA','REUSO','RESERVA','RECORTES','FUGA','RECIBO','PLAN','INSPECCION','FAMILIA','MES')
            or d > (now() at time zone 'America/Lima')::date + 1 then raise exception 'Misión o fecha inválida'; end if;
        compartida := m in ('PLAN','INSPECCION','FAMILIA','MES');
        inicio := case when m='MES' then date_trunc('month',d)::date when compartida then date_trunc('week',d)::date else d end;
        k := m || '/' || inicio::text || '/' || case when compartida then 'hogar' else md5(p_miembro::text) end;
        completar := (e->>'activo')::boolean;
        if completar and m in ('MES','FAMILIA') and not exists(select 1 from public.guardian_aporte where hogar=h and clave=k and activo) then
            if m='FAMILIA' then
                select count(*) into registros from public.guardian_aporte where hogar=h and activo
                    and dia between inicio and d and mision not in ('PLAN','INSPECCION','FAMILIA','MES');
                completar := registros >= 10;
            else
                select count(distinct dia) into registros from public.guardian_aporte where hogar=h and activo
                    and dia between inicio and d and mision in ('GRIFO','DUCHA','REUSO','CARGA','FUGA','RECIBO','LEGADO_CARGA','LEGADO_DUCHA','LEGADO_REUSO');
                completar := registros >= 8;
            end if;
        end if;
        insert into public.guardian_aporte as a values(h,k,m,d,p_miembro,nombre,completar,(e->>'revision')::integer)
        on conflict (hogar,clave) do update set activo=excluded.activo, revision=excluded.revision,
            dia=excluded.dia, autor_id=excluded.autor_id, apodo=excluded.apodo
        where (a.autor_id=p_miembro and a.revision<excluded.revision)
           or (not a.activo and a.autor_id<>p_miembro and excluded.activo);
    end loop;
    return coalesce((select jsonb_agg(jsonb_build_object('clave',clave,'mision',mision,'fecha',dia,
        'autor',apodo,'mio',autor_id=p_miembro,'activo',activo,'revision',revision))
        from public.guardian_aporte where hogar=h),'[]'::jsonb);
end $$;
revoke all on function public.guardian_sincronizar(uuid,uuid,jsonb) from public, authenticated;
grant execute on function public.guardian_sincronizar(uuid,uuid,jsonb) to anon;

-- La rotación del secreto conserva también la represa.
create or replace function public.familia_reiniciar(
    p_secreto uuid, p_nuevo uuid, p_miembro uuid, p_apodo text
) returns void
language plpgsql security definer set search_path = ''
as $$
declare
    v_hash  text := public.familia_hash(p_secreto);
    v_nuevo text := public.familia_hash(p_nuevo);
begin
    perform public.familia_exigir_miembro(v_hash, p_miembro);
    insert into public.familia_hogar (familia_hash, perfil)
    select v_nuevo, perfil from public.familia_hogar where familia_hash = v_hash;
    update public.guardian_aporte set hogar = v_nuevo where hogar = v_hash;
    update public.familia_evento set familia_hash = v_nuevo where familia_hash = v_hash;
    insert into public.familia_miembro (familia_hash, miembro_id, apodo) values (v_nuevo, p_miembro, btrim(p_apodo));
    delete from public.familia_hogar where familia_hash = v_hash;
end;
$$;
notify pgrst, 'reload schema';

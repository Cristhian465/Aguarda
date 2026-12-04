-- Los desbloqueos permanecen si se corrige un aporte y al cambiar de teléfono.
alter table public.familia_hogar add column if not exists etapa_guardian integer not null default 0;
create or replace function public.guardian_tablero(p_secreto uuid,p_miembro uuid,p_aportes jsonb)
returns jsonb language plpgsql security definer set search_path='' as $$
declare h text := public.familia_hash(p_secreto);
    filas jsonb;
    puntos bigint;
    etapa integer;
begin
    perform public.familia_exigir_miembro(h,p_miembro);
    perform 1 from public.familia_hogar where familia_hash=h for update;
    filas := public.guardian_sincronizar(p_secreto,p_miembro,p_aportes);
    select coalesce(sum(case mision
        when 'PLAN' then 40 when 'CARGA' then 40 when 'LEGADO_CARGA' then 40
        when 'RESERVA' then 20 when 'TAPA' then 20
        when 'FUGA' then 50 when 'INSPECCION' then 50 when 'RECORTES' then 50
        when 'FAMILIA' then 100 when 'MES' then 150 else 30 end),0)
    into puntos from public.guardian_aporte where hogar=h and activo;
    etapa := case when puntos>=6175 then 3 when puntos>=1800 then 2 when puntos>=550 then 1 else 0 end;
    update public.familia_hogar set etapa_guardian=greatest(etapa_guardian,etapa)
        where familia_hash=h returning etapa_guardian into etapa;
    return jsonb_build_object('aportes',filas,'etapa',etapa);
end $$;
revoke all on function public.guardian_tablero(uuid,uuid,jsonb) from public, authenticated;
grant execute on function public.guardian_tablero(uuid,uuid,jsonb) to anon;
revoke execute on function public.guardian_sincronizar(uuid,uuid,jsonb) from anon;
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
    insert into public.familia_hogar (familia_hash, perfil, sensor_guardian, etapa_guardian)
    select v_nuevo, perfil, sensor_guardian, etapa_guardian from public.familia_hogar where familia_hash = v_hash;
    update public.guardian_aporte set hogar = v_nuevo where hogar = v_hash;
    update public.familia_evento set familia_hash = v_nuevo where familia_hash = v_hash;
    insert into public.familia_miembro (familia_hash, miembro_id, apodo) values (v_nuevo, p_miembro, btrim(p_apodo));
    delete from public.familia_hogar where familia_hash = v_hash;
end;
$$;
notify pgrst, 'reload schema';

-- Liga del Agua: ranking mensual de distritos.
-- Se ejecuta una sola vez en Supabase: SQL Editor > New query > pegar este archivo > Run.
-- Requiere liga_del_agua.sql. Los hogares siguen enviando su resumen cada semana; esta función
-- junta las semanas cuyo lunes cae en el mes pedido. ranking_semana se mantiene para versiones anteriores.
--
-- Cada hogar cuenta una vez en el mes: se promedian sus semanas y se toma el último distrito que eligió.
-- Luego, como en el ranking semanal, el puntaje del distrito es la mediana de sus hogares, un hogar
-- verificado pesa el doble y un distrito con menos de 5 hogares no muestra puntaje.
create or replace function public.ranking_mes(p_mes date)
returns table (ubigeo text, hogares integer, verificados integer, puntaje numeric, litros_persona_dia numeric)
language sql stable security definer set search_path = ''
as $$
    with por_hogar as (
        select r.hogar_hash,
               (array_agg(r.ubigeo order by r.semana desc))[1] as ubigeo,
               avg(r.puntaje) as puntaje,
               avg(r.litros_persona_dia) as litros,
               bool_or(r.verificado) as verificado
        from public.liga_resumen r
        where r.semana >= date_trunc('month', p_mes)::date
          and r.semana < (date_trunc('month', p_mes) + interval '1 month')::date
        group by r.hogar_hash
    )
    select h.ubigeo,
           count(distinct h.hogar_hash)::integer,
           (count(distinct h.hogar_hash) filter (where h.verificado))::integer,
           case when count(distinct h.hogar_hash) >= 5
                then round((percentile_cont(0.5) within group (order by h.puntaje))::numeric, 1) end,
           case when count(distinct h.hogar_hash) >= 5
                then round((percentile_cont(0.5) within group (order by h.litros))::numeric, 1) end
    from por_hogar h
    cross join lateral generate_series(1, case when h.verificado then 2 else 1 end) as peso
    group by h.ubigeo;
$$;

revoke all on function public.ranking_mes(date) from public;
grant execute on function public.ranking_mes(date) to anon;

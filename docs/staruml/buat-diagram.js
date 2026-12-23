// Skrip ini dijalankan di konsol StarUML (Debug > Show DevTools) untuk membuat
// Class Diagram dan ERD SIBengkel, menyimpan SIBengkel.mdj, dan mengekspor PNG.
// Cara pakai: eval(require('fs').readFileSync('<folder ini>/buat-diagram.js', 'utf8'))
(async () => {
  const folder = 'D:/PBO/MiniProject2/SIBengkel02/docs/staruml';
  const f = app.factory;
  const project = app.project.getProject();
  project.name = 'SIBengkel';

  // ---------------- Class Diagram ----------------
  const model = f.createModel({ id: 'UMLModel', parent: project, modelInitializer: m => { m.name = 'SIBengkel' } });
  const cd = f.createDiagram({ id: 'UMLClassDiagram', parent: model, diagramInitializer: d => { d.name = 'Class Diagram SIBengkel' } });

  const tipe = {}; // nama -> view
  function kelas(nama, x, y, atribut, operasi, opsi = {}) {
    const v = f.createModelAndView({
      id: opsi.antarmuka ? 'UMLInterface' : 'UMLClass', parent: model, diagram: cd,
      x1: x, y1: y, x2: x + 160, y2: y + 60,
      modelInitializer: m => { m.name = nama; m.isAbstract = !!opsi.abstrak; if (opsi.stereotype) m.stereotype = opsi.stereotype }
    });
    if (opsi.antarmuka) v.suppressAttributes = true;
    for (const a of atribut) {
      const [n, t, vis] = a.split(':').map(s => s.trim());
      f.createModel({ id: 'UMLAttribute', parent: v.model, field: 'attributes',
        modelInitializer: m => { m.name = n; m.type = t; m.visibility = vis || 'private' } });
    }
    for (const o of operasi) {
      // format: "~nama(p1: T1, p2: T2): Kembali" ; awalan ~ = abstrak, # = protected, + = static
      let s = o, abstrak = false, statis = false, vis = 'public';
      if (s.startsWith('~')) { abstrak = true; s = s.slice(1) }
      if (s.startsWith('+')) { statis = true; s = s.slice(1) }
      if (s.startsWith('-')) { vis = 'private'; s = s.slice(1) }
      const nama = s.slice(0, s.indexOf('('));
      const isi = s.slice(s.indexOf('(') + 1, s.lastIndexOf(')'));
      const kembali = s.slice(s.lastIndexOf(')') + 1).replace(':', '').trim();
      const op = f.createModel({ id: 'UMLOperation', parent: v.model, field: 'operations',
        modelInitializer: m => { m.name = nama; m.isAbstract = abstrak; m.isStatic = statis; m.visibility = vis } });
      for (const p of isi.split(',').map(x => x.trim()).filter(Boolean)) {
        const [pn, pt] = p.split(':').map(x => x.trim());
        f.createModel({ id: 'UMLParameter', parent: op, field: 'parameters', modelInitializer: m => { m.name = pn; m.type = pt } });
      }
      if (kembali) {
        f.createModel({ id: 'UMLParameter', parent: op, field: 'parameters', modelInitializer: m => { m.type = kembali; m.direction = 'return' } });
      }
    }
    tipe[nama] = v;
    return v;
  }

  function relasi(id, ekor, kepala, atur) {
    return f.createModelAndView({
      id, parent: tipe[ekor].model, diagram: cd,
      tailView: tipe[ekor], headView: tipe[kepala], tailModel: tipe[ekor].model, headModel: tipe[kepala].model,
      modelInitializer: atur
    });
  }

  kelas('Pelanggan', 30, 30,
    ['id: int', 'kode: String', 'nama: String', 'noHp: String', 'noPolisi: String'],
    ['~getJenis(): String', '~hitungDiskon(totalBiaya: long): long', '~getBatasItem(): int',
     '~getLamaGaransi(): int', '~getInfoKhusus(): String', 'getKode(): String', 'setKode(kode: String)'],
    { abstrak: true });
  kelas('Reguler', 10, 420, ['alamat: String'],
    ['getJenis(): String', 'hitungDiskon(totalBiaya: long): long', 'getBatasItem(): int', 'getLamaGaransi(): int']);
  kelas('Member', 250, 420, ['noMember: String', 'PERSEN_DISKON: int'],
    ['getJenis(): String', 'hitungDiskon(totalBiaya: long): long', 'getBatasItem(): int', 'getLamaGaransi(): int']);

  kelas('Servis', 560, 30,
    ['id: int', 'noServis: String', 'tanggal: LocalDate', 'pelanggan: Pelanggan', 'petugas: Petugas',
     'keluhan: String', 'status: String', 'daftarDetail: List<DetailServis>'],
    ['tambahDetail(item: ItemServis, jumlah: int)', 'hapusDetail(indeks: int)', 'getTotalBiaya(): long',
     'getDiskon(): long', 'getTotalBayar(): long', 'setStatus(status: String)']);
  kelas('Petugas', 600, 480, ['id: int', 'username: String', 'password: String', 'nama: String'],
    ['getNama(): String', 'getUsername(): String']);
  kelas('DetailServis', 980, 30, ['item: ItemServis', 'jumlah: int', 'harga: long', 'subtotal: long'],
    ['getItem(): ItemServis', 'getJumlah(): int', 'getSubtotal(): long']);

  kelas('ItemServis', 1330, 30,
    ['id: int', 'kode: String', 'nama: String', 'harga: long', 'stok: int'],
    ['~getJenis(): String', '~hitungBiaya(jumlah: int): long', '~getPemakaianStok(jumlah: int): int',
     'isStokCukup(jumlah: int): boolean'],
    { abstrak: true });
  kelas('Jasa', 1250, 420, ['durasiMenit: int'],
    ['getJenis(): String', 'hitungBiaya(jumlah: int): long', 'getPemakaianStok(jumlah: int): int']);
  kelas('Sparepart', 1500, 420, ['merk: String', 'ONGKOS_PASANG: long'],
    ['getJenis(): String', 'hitungBiaya(jumlah: int): long', 'getPemakaianStok(jumlah: int): int']);

  kelas('Dao<T>', 30, 760, [],
    ['simpan(data: T)', 'ubah(data: T)', 'hapus(id: int)', 'cariSemua(): List<T>'], { antarmuka: true });
  kelas('PelangganDao', 10, 960, [], ['cari(kataKunci: String, jenis: String): List<Pelanggan>', 'kodeSudahAda(kode: String, idKecuali: int): boolean']);
  kelas('ItemServisDao', 370, 960, [], ['cari(kataKunci: String, jenis: String): List<ItemServis>', 'cariId(id: int): ItemServis']);
  kelas('ServisService', 760, 760, [], ['simpan(servis: Servis)', 'selesaikan(servis: Servis)', 'batalkan(servis: Servis)',
    'cari(kataKunci: String, status: String): List<Servis>']);
  kelas('ServisDao', 760, 980, [], ['simpan(servis: Servis)', 'batalkan(servis: Servis)', 'cariNomor(noServis: String): Servis']);
  kelas('ModelFactory', 1250, 760, [], ['+buatPelanggan(jenis: String): Pelanggan', '+buatItem(jenis: String): ItemServis']);

  const turunan = [['Reguler', 'Pelanggan'], ['Member', 'Pelanggan'], ['Jasa', 'ItemServis'], ['Sparepart', 'ItemServis']];
  for (const [a, b] of turunan) relasi('UMLGeneralization', a, b);
  relasi('UMLAssociation', 'Servis', 'DetailServis', m => {
    m.end1.aggregation = 'composite'; m.end1.multiplicity = '1'; m.end2.multiplicity = '1..*'; m.end2.name = 'daftarDetail' });
  relasi('UMLAssociation', 'Servis', 'Pelanggan', m => {
    m.end1.aggregation = 'shared'; m.end1.multiplicity = '0..*'; m.end2.multiplicity = '1'; m.end2.navigable = 'navigable' });
  relasi('UMLAssociation', 'Servis', 'Petugas', m => {
    m.end1.multiplicity = '0..*'; m.end2.multiplicity = '1'; m.end2.navigable = 'navigable' });
  relasi('UMLAssociation', 'DetailServis', 'ItemServis', m => {
    m.end1.multiplicity = '0..*'; m.end2.multiplicity = '1'; m.end2.navigable = 'navigable' });
  relasi('UMLInterfaceRealization', 'PelangganDao', 'Dao<T>');
  relasi('UMLInterfaceRealization', 'ItemServisDao', 'Dao<T>');
  relasi('UMLDependency', 'ServisService', 'ServisDao', m => { m.name = 'memakai' });
  relasi('UMLDependency', 'ServisService', 'Servis', m => { m.name = 'mengelola' });
  relasi('UMLDependency', 'ModelFactory', 'Pelanggan', m => { m.stereotype = 'create' });
  relasi('UMLDependency', 'ModelFactory', 'ItemServis', m => { m.stereotype = 'create' });

  // ---------------- ERD ----------------
  const data = f.createModel({ id: 'ERDDataModel', parent: project, modelInitializer: m => { m.name = 'db_sibengkel' } });
  const erd = f.createDiagram({ id: 'ERDDiagram', parent: data, diagramInitializer: d => { d.name = 'ERD db_sibengkel' } });
  const tabel = {};
  function entitas(nama, x, y, kolom) {
    const v = f.createModelAndView({ id: 'ERDEntity', parent: data, diagram: erd, x1: x, y1: y, x2: x + 200, y2: y + 60,
      modelInitializer: m => { m.name = nama } });
    tabel[nama] = { view: v, kolom: {} };
    for (const k of kolom) {
      const [n, t, pjg, sifat] = k;
      const c = f.createModel({ id: 'ERDColumn', parent: v.model, field: 'columns', modelInitializer: m => {
        m.name = n; m.type = t; m.length = pjg || '';
        m.primaryKey = (sifat || '').includes('PK'); m.foreignKey = (sifat || '').includes('FK');
        m.unique = (sifat || '').includes('U'); m.nullable = false;
      } });
      tabel[nama].kolom[n] = c;
    }
    return v;
  }
  entitas('petugas', 40, 40, [['id', 'INT', '', 'PK'], ['username', 'VARCHAR', '30', 'U'], ['password', 'CHAR', '64'], ['nama', 'VARCHAR', '60']]);
  entitas('pelanggan', 40, 330, [['id', 'INT', '', 'PK'], ['kode', 'VARCHAR', '10', 'U'], ['nama', 'VARCHAR', '60'],
    ['no_hp', 'VARCHAR', '13'], ['no_polisi', 'VARCHAR', '12'], ['jenis', 'ENUM', "'REGULER','MEMBER'"], ['info_khusus', 'VARCHAR', '100']]);
  entitas('servis', 420, 150, [['id', 'INT', '', 'PK'], ['no_servis', 'VARCHAR', '20', 'U'], ['tanggal', 'DATE'],
    ['pelanggan_id', 'INT', '', 'FK'], ['petugas_id', 'INT', '', 'FK'], ['keluhan', 'VARCHAR', '150'],
    ['status', 'ENUM', "'PROSES','SELESAI','BATAL'"], ['total_biaya', 'BIGINT'], ['diskon', 'BIGINT']]);
  entitas('detail_servis', 800, 150, [['id', 'INT', '', 'PK'], ['servis_id', 'INT', '', 'FK'], ['item_id', 'INT', '', 'FK'],
    ['jumlah', 'INT'], ['harga', 'BIGINT'], ['subtotal', 'BIGINT']]);
  entitas('item_servis', 1180, 150, [['id', 'INT', '', 'PK'], ['kode', 'VARCHAR', '10', 'U'], ['nama', 'VARCHAR', '60'],
    ['harga', 'BIGINT'], ['stok', 'INT'], ['jenis', 'ENUM', "'JASA','SPAREPART'"], ['info_khusus', 'VARCHAR', '50']]);

  const rujuk = [['servis', 'pelanggan_id', 'pelanggan'], ['servis', 'petugas_id', 'petugas'],
                 ['detail_servis', 'servis_id', 'servis'], ['detail_servis', 'item_id', 'item_servis']];
  for (const [anak, fk, induk] of rujuk) {
    app.engine.setProperty(tabel[anak].kolom[fk], 'referenceTo', tabel[induk].kolom['id']);
    f.createModelAndView({ id: 'ERDRelationship', parent: data, diagram: erd,
      tailView: tabel[induk].view, headView: tabel[anak].view, tailModel: tabel[induk].view.model, headModel: tabel[anak].view.model,
      modelInitializer: m => { m.name = fk; m.end1.cardinality = '1'; m.end2.cardinality = '0..*' } });
  }

  await app.project.save(folder + '/SIBengkel.mdj');
  app.diagrams.setCurrentDiagram(cd);
  return 'selesai';
})().then(console.log, e => console.error(e));

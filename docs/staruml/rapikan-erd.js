// Memberi jarak antartabel pada ERD, lalu ekspor ulang PNG dan simpan proyek.
(async () => {
  const folder = 'D:/PBO/MiniProject2/SIBengkel02/docs/staruml/';
  const erd = app.repository.select('@ERDDiagram')[0];
  const posisi = { petugas: [40, 30], pelanggan: [40, 400], servis: [560, 170], detail_servis: [1150, 170], item_servis: [1640, 170] };
  for (const v of erd.ownedViews) {
    if (v instanceof type.ERDEntityView && posisi[v.model.name]) {
      app.engine.setProperty(v, 'left', posisi[v.model.name][0]);
      app.engine.setProperty(v, 'top', posisi[v.model.name][1]);
    }
  }
  for (const v of erd.ownedViews) {
    if (v instanceof type.EdgeView) app.engine.setProperty(v, 'lineStyle', 1); // rectilinear
  }
  app.diagrams.setCurrentDiagram(erd);
  app.diagrams.repaint();
  await new Promise(r => setTimeout(r, 800));
  await app.commands.execute('project:export-diagram-to-png', erd, folder + 'erd.png');
  await app.project.save(folder + 'SIBengkel.mdj');
  return 'erd rapi';
})().then(console.log, console.error);

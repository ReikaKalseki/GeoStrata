/*******************************************************************************
 * @author Reika Kalseki
 *
 * Copyright 2017
 *
 * All rights reserved.
 * Distribution of the software in any form is only allowed with
 * explicit, prior permission from the owner.
 ******************************************************************************/
package Reika.GeoStrata.World;

import java.util.HashSet;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import Reika.DragonAPI.Instantiable.Data.Immutable.Coordinate;
import Reika.DragonAPI.Interfaces.Subgenerator;
import Reika.GeoStrata.API.RockGenerationPatterns.RockGenerationPattern;
import Reika.GeoStrata.API.RockProofStone;
import Reika.GeoStrata.Base.RockBlock;
import Reika.GeoStrata.Registry.GeoOptions;
import Reika.GeoStrata.Registry.RockShapes;
import Reika.GeoStrata.Registry.RockTypes;

public class WorldGenGeoRock extends WorldGenerator implements Subgenerator {

	private final int size;
	private final RockTypes rock;
	private final Block overwrite;
	private final Block id;
	private final RockGenerationPattern generator;

	public WorldGenGeoRock(RockGenerationPattern p, RockTypes r, int size) {
		this.size = size;
		overwrite = Blocks.stone;
		rock = r;
		id = rock.getID(RockShapes.SMOOTH);
		generator = p;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		HashSet<Coordinate> toPlace = this.compute(world, rand, x, y, z);
		for (Coordinate c : toPlace) {
			c.setBlock(world, id, 0, 2);
		}
		return toPlace.size() > 0;
	}

	public HashSet<Coordinate> compute(World world, Random rand, int x, int y, int z) {
		float f = rand.nextFloat() * (float)Math.PI;
		float sinf = MathHelper.sin(f);
		float cosf = MathHelper.cos(f);
		double d0 = x + 8 + sinf * size / 8;
		double d1 = x + 8 - sinf * size / 8;
		double d2 = z + 8 + cosf * size / 8;
		double d3 = z + 8 - cosf * size / 8;
		double d4 = y + rand.nextInt(3) - 2;
		double d5 = y + rand.nextInt(3) - 2;

		HashSet<Coordinate> toPlace = new HashSet();

		for (int l = 0; l <= size; ++l) {
			double lf = l/size;
			double d6 = d0 + (d1 - d0) * lf;
			double d7 = d4 + (d5 - d4) * lf;
			double d8 = d2 + (d3 - d2) * lf;
			double d9 = rand.nextDouble() * size / 16;
			double sinl = 0.5*((MathHelper.sin(l * (float)Math.PI / size) + 1) * d9 + 1);
			int i1 = MathHelper.floor_double(d6 - sinl);
			int j1 = MathHelper.floor_double(d7 - sinl);
			int k1 = MathHelper.floor_double(d8 - sinl);
			int l1 = MathHelper.floor_double(d6 + sinl);
			int i2 = MathHelper.floor_double(d7 + sinl);
			int j2 = MathHelper.floor_double(d8 + sinl);

			for (int dx = i1; dx <= l1; dx++) {
				double d12 = (dx + 0.5D - d6) / sinl;
				if (d12 * d12 < 1) {
					for (int dy = j1; dy <= i2; dy++) {
						double d13 = (dy + 0.5D - d7) / sinl;
						if (d12 * d12 + d13 * d13 < 1) {
							for (int dz = k1; dz <= j2; dz++) {
								double d14 = (dz + 0.5D - d8) / sinl;
								if (d12 * d12 + d13 * d13 + d14 * d14 < 1) {
									Block b = world.getBlock(dx, dy, dz);
									int meta = world.getBlockMetadata(dx, dy, dz);
									if (canGenerateIn(world, dx, dy, dz, b, meta, overwrite)) {
										toPlace.add(new Coordinate(dx, dy, dz));
									}
								}
							}
						}
					}
				}
			}
		}

		return toPlace;
	}

	public static boolean canGenerateIn(World world, int x, int y, int z, Block b, int meta, Block target) {
		if (b instanceof RockProofStone && ((RockProofStone)b).blockRockGeneration(world, x, y, z, b, meta))
			return false;
		if (!GeoOptions.OVERGEN.getState() && b instanceof RockBlock)
			return false;
		return b.isReplaceableOreGen(world, x, y, z, target);
	}

	@Override
	public Object getParentGenerator() {
		return generator;
	}

}
